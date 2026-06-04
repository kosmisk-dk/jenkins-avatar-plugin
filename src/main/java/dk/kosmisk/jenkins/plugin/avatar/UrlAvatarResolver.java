package dk.kosmisk.jenkins.plugin.avatar;

import hudson.Extension;
import hudson.model.User;
import hudson.tasks.UserAvatarResolver;
import hudson.tasks.MailAddressResolver;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.security.Security;
import java.util.Collection;
import java.util.HashMap;
import java.util.logging.Logger;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Extension
public class UrlAvatarResolver extends UserAvatarResolver {

    private static final Logger LOG = Logger.getLogger(UrlAvatarResolver.class.getName());

    private static final Set<String> DIGESTS = Set.of(Stream.of(Security.getProviders())
            .map(Provider::getServices)
            .flatMap(Collection::stream)
            .map(Provider.Service::getAlgorithm)
            .filter(s -> s.matches("\\w(?:-?\\w)*"))
            .distinct()
            .toArray(String[]::new));

    private static final Map<String, String> DIGEST_TO_REAL_NAME = Stream.concat(
            DIGESTS.stream()
                    .map(a -> Map.entry(a.toLowerCase(Locale.ROOT), a)),
            DIGESTS.stream()
                    .map(a -> Map.entry(a.toLowerCase(Locale.ROOT).replace("-", ""), a)))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (l, r) -> r));

    private static final Pattern REPLACE = Pattern.compile("\\{(w|h|username|fullname|email)(?::(" + String.join("|", DIGEST_TO_REAL_NAME.keySet()) + "))?\\}", Pattern.CASE_INSENSITIVE);

    public UrlAvatarResolver() {
        LOG.fine(() -> "Supported avatyar url digests: " + DIGESTS.stream().sorted().toList());
    }

    @Override
    public String findAvatarFor(User user, int width, int height) {
        String template = AvatarLinkerConfiguration.get().getAvatarUrl();
        if (template == null || template.isEmpty()) {
            return null;
        }
        Map<String, String> map = Map.of(
                "w", String.valueOf(width),
                "h", String.valueOf(height),
                "username", user.getId(),
                "fullname", user.getFullName(),
                "email", MailAddressResolver.resolve(user));
        try {
            return build(template, map);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error resolving avatar url", e);
            return null;
        }
    }

    private String build(String template, Map<String, String> map) {
        Matcher matcher = REPLACE.matcher(template);
        StringBuilder url = new StringBuilder();
        int idx = 0;
        while (matcher.find()) {
            url.append(template.substring(idx, matcher.start()));
            String value = map.getOrDefault(matcher.group(1).toLowerCase(Locale.ROOT), "");
            if (( value == null || value.isEmpty() ) && !AvatarLinkerConfiguration.get().isAvatarUrlAllowEmpty()) {
                return null; // Probably using email, with no email defined
            }
            try {
                if (matcher.group(2) != null) {
                    MessageDigest digest = MessageDigest.getInstance(DIGEST_TO_REAL_NAME.get(matcher.group(2).toLowerCase(Locale.ROOT)));
                    digest.update(value.getBytes(StandardCharsets.UTF_8));
                    StringBuilder hexString = new StringBuilder();
                    for (byte b : digest.digest()) {
                        String hex = Integer.toHexString(0xff & b);
                        if (hex.length() == 1)
                            hexString.append('0');
                        hexString.append(hex);
                    }
                    value = hexString.toString();
                }
            } catch (NoSuchAlgorithmException ex) {
                LOG.log(Level.SEVERE, "Error finding digest", ex);
            }
            value = URLEncoder.encode(value, StandardCharsets.UTF_8);
            url.append(value);
            idx = matcher.end();
        }
        url.append(template.substring(idx));
        return url.toString();
    }
}
