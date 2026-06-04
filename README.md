# Avatar Linker Plugin

Avatar Linker is a Jenkins plugin that lets administrators configure user avatar URLs from a template.

Instead of storing avatar images directly in Jenkins, the plugin resolves each user avatar by expanding variables in a configured URL. This makes it possible to integrate Jenkins avatars with external services such as Gravatar, internal profile systems, or company avatar endpoints.

## Intent

The purpose of this plugin is to provide a simple way to link Jenkins users to externally hosted avatars.

For example, an administrator can configure a URL template like:

```text
https://gravatar.com/avatar/{email:sha-256}
```

When Jenkins requests an avatar for a user, the plugin replaces `{email:sha-256}` with the SHA-256 hash of the user’s email address and returns the resulting URL.

## Configuration

The plugin is configured globally in Jenkins.

Go to:

```text
Manage Jenkins → System → Avatar Linker
```

### Avatar URL

The avatar URL is a template used to generate avatar links for Jenkins users.

Supported substitutions:

| Variable     | Description                      |
| ------------ | -------------------------------- |
| `{username}` | The Jenkins user ID / login name |
| `{fullname}` | The full name of the user        |
| `{email}`    | The email address of the user    |
| `{w}`        | Requested avatar width           |
| `{h}`        | Requested avatar height          |

Example:

```text
https://example.com/avatar/{username}?size={w}x{h}
```

Another example using Gravatar:

```text
https://gravatar.com/avatar/{email:sha-256}
```

### Digest / Hash Support

Substitutions can optionally be hashed using a digest algorithm supported by the Java runtime.

Format:

```text
{variable:digest}
```

Examples:

```text
{email:sha-256}
{email:md5}
{username:sha1}
```

Digest names are matched case-insensitively, and dashes may be omitted depending on the algorithm name.

### Allow Empty Substitutions

The **Avatar URL Allow Empty substitutions** option controls what happens when a substituted value is empty.

For example, if the template uses `{email}` but a Jenkins user has no email address configured:

* If disabled, no avatar URL is returned.
* If enabled, the empty value is still substituted and the URL is returned.

## Example Configuration

```text
https://gravatar.com/avatar/{email:sha-256}?s={w}
```

For a user with the email address:

```text
user@example.com
```

Jenkins will generate a Gravatar-compatible avatar URL using the SHA-256 hash of the email address.

## Notes

* Substituted values are URL-encoded automatically.
* If no Avatar URL is configured, the plugin does not provide an avatar.
* The available digest algorithms depend on the Java runtime used by Jenkins.
