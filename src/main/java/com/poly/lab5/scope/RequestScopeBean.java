package com.poly.lab5.scope;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/**
 * Mỗi request có một object mới, bị hủy khi request kết thúc.
 */
@Component
@RequestScope
public class RequestScopeBean extends ScopeInfo {
}
