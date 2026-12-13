package com.poly.lab5.repository;

import com.poly.lab5.model.Workshop;

import java.util.List;
import java.util.Optional;

public interface WorkshopRepository {
    /** Lấy toàn bộ workshop. */
    List<Workshop> layTatCa();

    /** Tìm workshop theo mã. */
    Optional<Workshop> timTheoMa(int ma);
}
