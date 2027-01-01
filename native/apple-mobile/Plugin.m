#import "SurfaceApplePlugin.h"
#import "../apple-links.h"

const char *surface_deep_links_scheme(void) { return NSBundle.mainBundle.bundleIdentifier.UTF8String; }
void surface_deep_links_open(const char *url) {
    if (!url) return;
    @autoreleasepool { receive([NSString stringWithUTF8String:url]); }
}
SURFACE_APPLE_PLUGIN(deep_links, ^(NSString *op, NSDictionary *args, SurfaceCompletion done) {
    if ([op isEqual:@"next"]) done(nextLink(), nil);
    else done(nil, @"unknown_operation");
})
