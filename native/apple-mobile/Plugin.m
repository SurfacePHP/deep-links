#import "SurfaceApplePlugin.h"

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

const char *surface_deep_links_scheme(void) { return NSBundle.mainBundle.bundleIdentifier.UTF8String; }
void surface_deep_links_open(const char *url) {
    @autoreleasepool { receive([NSString stringWithUTF8String:url]); }
}
SURFACE_APPLE_PLUGIN(deep_links, ^(NSString *op, NSDictionary *args, SurfaceCompletion done) {
    if ([op isEqual:@"next"]) done(nextLink(), nil);
    else done(nil, @"unknown_operation");
})
