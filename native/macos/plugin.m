#define PLUGIN_ID "deep_links"
#include "abi.h"

#import "../apple-links.h"

static NSDictionary *dispatch(NSString *op, NSDictionary *payload) {
    if ([op isEqual:@"scheme"]) return success(NSBundle.mainBundle.bundleIdentifier);
    if ([op isEqual:@"receive"]) return success(@(receive(text(payload,@"url"))));
    if ([op isEqual:@"next"]) return success(nextLink());
    return failure(@"unknown operation");
}
