package com.poly.lab5.scope;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.ApplicationScope;

/**
 * Một object cho cả ứng dụng web, tạo khi được dùng lần đầu.
 */
@Component
@ApplicationScope
public class ApplicationScopeBean extends ScopeInfo {
}
