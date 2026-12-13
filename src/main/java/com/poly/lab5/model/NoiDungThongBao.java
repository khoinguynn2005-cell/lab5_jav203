package com.poly.lab5.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Một thông báo đã soạn xong: gửi bằng kênh nào, nội dung gì.
 */
@Getter
@AllArgsConstructor
public class NoiDungThongBao {
    private final String tenKenh;
    private final String noiDung;
}
