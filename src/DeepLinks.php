<?php

declare(strict_types=1);

namespace Surface\DeepLinks;

use InvalidArgumentException;
use Surface\Native;
use Surface\NativeRequest;

final class DeepLinks
{
    public static function next(): NativeRequest
    {
        return Native::request('deep_links', 'next');
    }

    /** Reject ambiguous query fields, fragments and unexpected redirect targets. */
    public static function authorizationCode(string $url, string $redirect, #[\SensitiveParameter] string $state): string
    {
        if ($state === '' || !preg_match('~\A[a-z][a-z0-9+.-]*://[A-Za-z0-9.-]+(?:/[\w./-]*)?\z~', $redirect)
            || !str_starts_with($url, $redirect . '?') || str_contains($url, '#') || strlen($url) > 8192
            || preg_match('/[\x00-\x20\x7f]|%(?![A-Fa-f0-9]{2})/', $url)) {
            throw new InvalidArgumentException('Unexpected redirect.');
        }
        $fields = [];
        foreach (explode('&', substr($url, strlen($redirect) + 1)) as $pair) {
            [$key, $value] = array_pad(explode('=', $pair, 2), 2, '');
            $key = urldecode($key);
            $value = urldecode($value);
            if ($key === '' || preg_match('/[\x00-\x1f\x7f]/', $key . $value)) {
                throw new InvalidArgumentException('Invalid callback parameter.');
            }
            if (isset($fields[$key])) {
                throw new InvalidArgumentException('Duplicate callback parameter.');
            }
            $fields[$key] = $value;
        }
        if (isset($fields['error']) || !hash_equals($state, $fields['state'] ?? '') || ($fields['code'] ?? '') === '') {
            throw new InvalidArgumentException('Invalid authorization response.');
        }
        return $fields['code'];
    }
}
