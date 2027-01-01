<p align="center">
  <a href="https://github.com/SurfacePHP/surface"><img src="docs/banner.svg" alt="SurfacePHP Deep Links" width="100%"></a>
</p>

<p align="center"><strong>Receive mobile and desktop links and validate OAuth callbacks</strong></p>

<p align="center"><a href="LICENSE">MIT</a> · <a href="https://opencollective.com/surfacephp">Sponsor SurfacePHP</a></p>

Install from the local catalog in a Surface project with `surface plugin add deep-links`.
Rebuild the native app. These entry points require a custom build.

```php
use Surface\DeepLinks\DeepLinks;

DeepLinks::next()->then(static function (?string $url) use ($openItem) {
    if ($url === 'dev.example.app://open/inbox') $openItem('inbox');
});
```

Android launches `${applicationId}://open/...`. Call next() on start/resume; it consumes the oldest URL or returns null. The last 16 links survive Activity changes, not process death. Treat all links as untrusted. For OAuth call `DeepLinks::authorizationCode($url, $redirectUri, $oneTimeState)` and exchange the code with PKCE. Prefer verified HTTPS App Links in production; custom schemes do not prove sender identity.

## Migration to 1.0.0

Preserve the bundle identifier when upgrading. Rebuild the custom client
before enabling HTTPS. The `incoming` example covers both cold and resumed
launches. Drain `next()` until it returns `null`.

`authorizationCode()` throws `InvalidArgumentException` on a mismatched redirect or
state, provider error, fragment, missing code, duplicate key, malformed percent
escape or control character. In 1.0 RC, encode spaces and literal `%` in the query;
malformed escapes and decoded control characters are rejected. Consume a state once
in your application and avoid recording the callback URL in logs.

Run `php tests/contract.php /path/to/sdk/autoload.php` for the PHP bridge contract.
Regenerate the manifest AAR with `php bin/manifest` after editing XML.

### Android App Links

To opt in to HTTPS links in a custom build:

```sh
SURFACE_ANDROID_APP_ID=dev.example.app SURFACE_DEEP_LINKS_HOST=login.example.org \
  surface build . ../links.apk --platform android
```

Serve `https://login.example.org/.well-known/assetlinks.json` as JSON without
redirects. Include the `delegate_permission/common.handle_all_urls` relation
with an `android_app` target, your package name and the SHA-256 fingerprint
of the signing certificate. Check `adb shell pm get-app-links dev.example.app`
for `verified`. Opening `https://login.example.org/open/inbox` should now return
that URL once from `next()`. A different host, a disabled or unverified domain
or an unrelated path is ignored, including when an explicit intent targets
the activity. Match exact routes in your app; a verified domain alone does
not authenticate the sender. Omit the variable to keep custom schemes only.


## Desktop support

Windows and Linux: configure the OS scheme handler to pass a single URL argument to
the packaged executable. Only process startup is supported. On Linux, run
`SURFACE_APP_ID=dev.example.app surface build . ../inbox`, then
`../inbox/surface 'dev.example.app://open/inbox'`. Expect one link, then `null`.
Keep the built-in launcher so the SDK sets the same app ID for the plugin.


## Additional platforms

On iOS and macOS use the platform-bridges SDK and a unique app bundle ID. The SDK registers the bundle identifier as a custom scheme. Use `<bundle-id>://open/...` and drain `next()` on resume. Up to 16 URLs are retained in memory. No verified HTTPS association.

The Apple receiver requires the literal authority `open`. It discards user
info, ports, escaped host names, raw whitespace, backslashes, control
characters and URLs over 8,192 UTF-16 code units. Percent-encode spaces
in the path and query. Overflow drops the oldest link. In a disposable
simulator, try `xcrun simctl openurl <udid> 'dev.example.app://open/inbox'`
before and after bringing the app to the foreground. Expect one matching
URL per launch event and then `null`.
