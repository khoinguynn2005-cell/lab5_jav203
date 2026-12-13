package com.poly.lab5.repository;

import com.poly.lab5.model.LuotDangKy;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Repository giả lập: danh sách đăng ký lưu trong bộ nhớ, mất khi tắt ứng dụng.
 * Bean này là singleton nên dùng collection an toàn khi nhiều request truy cập cùng lúc.
 */
@Repository
public class DangKyTrongBoNhoRepository implements DangKyRepository {

    private final List<LuotDangKy> cacLuotDangKy = new CopyOnWriteArrayList<>();
    private final AtomicInteger boDemMa = new AtomicInteger();

    @Override
    public LuotDangKy luu(LuotDangKy luotDangKy) {
        luotDangKy.setMa(boDemMa.incrementAndGet());
        cacLuotDangKy.add(luotDangKy);
        return luotDangKy;
    }

    @Override
    public List<LuotDangKy> layTatCa() {
        return List.copyOf(cacLuotDangKy);
    }

    @Override
    public int demTheoWorkshop(int maWorkshop) {
        return (int) cacLuotDangKy.stream()
                .filter(r -> r.getMaWorkshop() == maWorkshop)
                .count();
    }

    @Override
    public boolean daDangKy(int maWorkshop, String mssv) {
        return cacLuotDangKy.stream()
                .anyMatch(r -> r.getMaWorkshop() == maWorkshop
                        && r.getMssv().equalsIgnoreCase(mssv));
    }
}
