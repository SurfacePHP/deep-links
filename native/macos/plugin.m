#define PLUGIN_ID "deep_links"
#include "abi.h"

static NSMutableArray<NSString *> *links;
static void receive(NSString *raw) {
    if (!raw.length || raw.length > 8192) return;
    NSURLComponents *parts = [NSURLComponents componentsWithString:raw];
    if (!parts.scheme.length || [parts.scheme caseInsensitiveCompare:NSBundle.mainBundle.bundleIdentifier] != NSOrderedSame ||
        ![parts.host isEqual:@"open"] || parts.user || parts.password || parts.port) return;
    @synchronized (NSBundle.mainBundle) {
        if (!links) links = [NSMutableArray array];
        if (links.count == 16) [links removeObjectAtIndex:0];
        [links addObject:raw];
    }
}
static id nextLink(void) {
    @synchronized (NSBundle.mainBundle) {
        NSString *url = links.firstObject;
        if (url) [links removeObjectAtIndex:0];
        return url ?: (id)NSNull.null;
    }
}

static NSDictionary *dispatch(NSString *op, NSDictionary *payload) {
    if ([op isEqual:@"scheme"]) return success(NSBundle.mainBundle.bundleIdentifier);
    if ([op isEqual:@"receive"]) { receive(text(payload,@"url")); return success(@YES); }
    if ([op isEqual:@"next"]) return success(nextLink());
    return failure(@"unknown operation");
}
