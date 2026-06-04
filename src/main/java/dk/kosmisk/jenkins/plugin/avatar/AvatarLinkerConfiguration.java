package dk.kosmisk.jenkins.plugin.avatar;

import hudson.Extension;
import jenkins.model.GlobalConfiguration;
import org.kohsuke.stapler.DataBoundSetter;

@Extension
public class AvatarLinkerConfiguration extends GlobalConfiguration {

    private String avatarUrl;
    private boolean avatarUrlAllowEmpty;

    public AvatarLinkerConfiguration() {
        load();
    }

    public static AvatarLinkerConfiguration get() {
        return GlobalConfiguration.all().get(AvatarLinkerConfiguration.class);
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    @DataBoundSetter
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
        save();
    }

    public boolean isAvatarUrlAllowEmpty() {
        return avatarUrlAllowEmpty;
    }

    @DataBoundSetter
    public void setAvatarUrlAllowEmpty(boolean avatarUrlAllowEmpty) {
        this.avatarUrlAllowEmpty = avatarUrlAllowEmpty;
        save();
    }
}
