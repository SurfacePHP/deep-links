#import <dispatch/dispatch.h>

static NSMutableArray<NSString *> *linkQueue(void) {
    static NSMutableArray<NSString *> *queue;
    static dispatch_once_t once;
    dispatch_once(&once, ^{ queue = [NSMutableArray array]; });
    return queue;
}

static BOOL receive(NSString *raw) {
    NSString *scheme = NSBundle.mainBundle.bundleIdentifier;
    if (!scheme.length || ![raw isKindOfClass:NSString.class] || !raw.length || raw.length > 8192 ||
        [raw rangeOfCharacterFromSet:NSCharacterSet.controlCharacterSet].location != NSNotFound ||
        [raw rangeOfCharacterFromSet:NSCharacterSet.whitespaceAndNewlineCharacterSet].location != NSNotFound ||
        [raw containsString:@"\\"]) return NO;
    // Validate the authority exactly as received. URL parsers may normalize
    // escapes, empty ports and user info before returning the host.
    NSUInteger n = scheme.length;
    if (raw.length < n + 7 || [[raw substringToIndex:n] caseInsensitiveCompare:scheme] != NSOrderedSame ||
        ![[raw substringWithRange:NSMakeRange(n, 7)] isEqual:@"://open"]) return NO;
    if (raw.length > n + 7) {
        unichar separator = [raw characterAtIndex:n + 7];
        if (separator != '/' && separator != '?' && separator != '#') return NO;
    }
    NSMutableArray *links = linkQueue();
    @synchronized (links) {
        if (links.count == 16) [links removeObjectAtIndex:0];
        [links addObject:[raw copy]];
    }
    return YES;
}

static id nextLink(void) {
    NSMutableArray *links = linkQueue();
    @synchronized (links) {
        NSString *url = links.firstObject;
        if (url) [links removeObjectAtIndex:0];
        return url ?: (id)NSNull.null;
    }
}
