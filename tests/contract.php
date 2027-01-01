<?php

declare(strict_types=1);

use Surface\DeepLinks\DeepLinks;

require ($argv[1] ?? dirname(__DIR__) . '/vendor/autoload.php');
require_once dirname(__DIR__) . '/src/DeepLinks.php';

function surface_native_call(string $plugin, string $op, string $payload): string
{
    if ($plugin !== 'deep_links' || $op === 'poll') {
        throw new LogicException('Unexpected route');
    }
    json_decode($payload, true, flags: JSON_THROW_ON_ERROR);
    return '{"ok":true,"value":null}';
}

DeepLinks::next();
try {
    DeepLinks::authorizationCode('demo://open?state=x&code=a', 'demo://open', 'y');
    throw new LogicException('Invalid input accepted');
} catch (InvalidArgumentException) {
}
if (DeepLinks::authorizationCode('demo://open?state=x&code=a%2Bb', 'demo://open', 'x') !== 'a+b') {
    throw new LogicException('Code changed');
}
foreach (['%', '%2', 'a%GG', 'a%0D%0A', 'a%00', 'a b', 'a#', 'a&=v', 'a&%63ode=b', 'a&state=x', 'a&error=bad'] as $input) {
    try {
        DeepLinks::authorizationCode("demo://open?state=x&code=$input", 'demo://open', 'x');
        throw new LogicException('Malformed callback accepted');
    } catch (InvalidArgumentException) {
    }
}
if (DeepLinks::authorizationCode('demo://open?code=ab%2B%3D&state=%25%2B', 'demo://open', '%+') !== 'ab+=') {
    throw new LogicException('Encoded state or code changed');
}
echo "DeepLinks contract passed\n";
