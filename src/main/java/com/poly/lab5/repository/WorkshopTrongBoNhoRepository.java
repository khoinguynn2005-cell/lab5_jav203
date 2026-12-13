package com.poly.lab5.repository;

import com.poly.lab5.model.Workshop;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository giả lập: danh sách workshop mẫu lưu trong bộ nhớ.
 * Dữ liệu chỉ được ghi trong constructor, sau đó chỉ đọc.
 */
@Repository
public class WorkshopTrongBoNhoRepository implements WorkshopRepository {

    private final Map<Integer, Workshop> cacWorkshop = new LinkedHashMap<>();

    public WorkshopTrongBoNhoRepository() {
        themWorkshop(new Workshop(1, "Spring Boot cho người mới bắt đầu", "ThS. Nguyễn Văn An",
                LocalDateTime.of(2026, 12, 5, 8, 30), "Phòng P.301", 30));
        themWorkshop(new Workshop(2, "Làm việc nhóm với Git và GitHub", "KS. Trần Thị Bình",
                LocalDateTime.of(2026, 12, 8, 13, 30), "Phòng Lab L.202", 2));
        themWorkshop(new Workshop(3, "Thiết kế REST API", "ThS. Lê Minh Châu",
                LocalDateTime.of(2026, 12, 12, 8, 30), "Phòng P.405", 25));
        themWorkshop(new Workshop(4, "Ứng dụng AI trong lập trình", "TS. Phạm Quốc Dũng",
                LocalDateTime.of(2026, 12, 19, 9, 0), "Hội trường A", 50));
    }

    private void themWorkshop(Workshop workshop) {
        cacWorkshop.put(workshop.getMa(), workshop);
    }

    @Override
    public List<Workshop> layTatCa() {
        return new ArrayList<>(cacWorkshop.values());
    }

    @Override
    public Optional<Workshop> timTheoMa(int ma) {
        return Optional.ofNullable(cacWorkshop.get(ma));
    }
}
