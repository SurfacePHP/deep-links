# DeepLinks

Receive Android links and validate OAuth callbacks. Private development package, `composer require surfacephp/deep-links:dev-main`
after registering this repository as a Composer VCS source. Rebuild the native app.

```php
use Surface\DeepLinks\DeepLinks;

DeepLinks::next();
```

Android launches `${applicationId}://open/...`. Call next() on start/resume; it consumes the oldest URL or returns null. The last 16 links survive Activity changes, not process death. Treat all links as untrusted. For OAuth call `DeepLinks::authorizationCode($url, $redirectUri, $oneTimeState)` and exchange the code with PKCE. Prefer verified HTTPS App Links in production; custom schemes do not prove sender identity.

Run `composer test` for the PHP bridge contract. Native behavior requires a device.
 Regenerate the manifest AAR with `python3 bin/manifest` after editing XML.
