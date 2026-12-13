package com.poly.lab5.scope;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Phần chung của các bean dùng để quan sát scope. Class này không phải bean.
 * Mỗi object có mã và thời điểm tạo riêng: mã đổi nghĩa là Spring đã tạo object mới.
 */
public abstract class ScopeInfo {

    private static final Logger log = LoggerFactory.getLogger(ScopeInfo.class);

    private final String ma = UUID.randomUUID().toString().substring(0, 8);
    private final LocalDateTime thoiDiemTao = LocalDateTime.now();
    private final AtomicInteger soLuotTruyCap = new AtomicInteger();

    /** Spring gọi sau khi tạo bean. */
    @PostConstruct
    void khiTao() {
        log.info("TẠO bean {} mã {}", getClass().getSimpleName(), ma);
    }

    /** Spring gọi trước khi hủy bean. */
    @PreDestroy
    void khiHuy() {
        log.info("HỦY bean {} mã {}", getClass().getSimpleName(), ma);
    }

    /** Ghi nhận thêm một lượt truy cập vào object này. */
    public void visit() {
        soLuotTruyCap.incrementAndGet();
    }

    public String getMa() {
        return ma;
    }

    public LocalDateTime getThoiDiemTao() {
        return thoiDiemTao;
    }

    public int getSoLuotTruyCap() {
        return soLuotTruyCap.get();
    }
}
