package com.poly.lab5.scope;

import org.springframework.stereotype.Component;

/**
 * Scope mặc định: cả ứng dụng chỉ có một object, tạo ngay lúc khởi động.
 */
@Component
public class SingletonScopeBean extends ScopeInfo {
}
