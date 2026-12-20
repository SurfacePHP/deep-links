<p align="center">
  <a href="https://github.com/SurfacePHP/surface"><img src="docs/banner.svg" alt="SurfacePHP Deep Links" width="100%"></a>
</p>

<p align="center"><strong>Receive mobile and desktop links and validate OAuth callbacks</strong></p>

<p align="center">
  <a href="https://packagist.org/packages/surfacephp/deep-links"><img alt="Packagist downloads" src="https://img.shields.io/packagist/dt/surfacephp/deep-links?style=flat-square&amp;logo=packagist"></a>
</p>

<p align="center"><a href="LICENSE">MIT</a> · <a href="https://opencollective.com/surfacephp">Sponsor SurfacePHP</a></p>

Receive Android links and validate OAuth callbacks.

Install with `composer require surfacephp/deep-links`. Rebuild the native app.

```php
use Surface\DeepLinks\DeepLinks;

DeepLinks::next();
```

Android launches `${applicationId}://open/...`. Call next() on start/resume; it consumes the oldest URL or returns null. The last 16 links survive Activity changes, not process death. Treat all links as untrusted. For OAuth call `DeepLinks::authorizationCode($url, $redirectUri, $oneTimeState)` and exchange the code with PKCE. Prefer verified HTTPS App Links in production; custom schemes do not prove sender identity.

Run `composer test` for the PHP bridge contract. Native behavior requires a device.
 Regenerate the manifest AAR with `python3 bin/manifest` after editing XML.


## Desktop support

Windows and Linux: configure the OS scheme handler to pass a single URL argument to the packaged executable. Linux launchers that do not forward arguments must pass it to surface.bin through a wrapper. Only process startup is supported. The scheme must match SURFACE_APP_ID.


## Additional platforms

On iOS and macOS use the platform-bridges SDK and a unique app bundle ID. The SDK registers the bundle identifier as a custom scheme. Use `<bundle-id>://open/...` and drain `next()` on resume. Up to 16 URLs are retained in memory. No verified HTTPS association.
