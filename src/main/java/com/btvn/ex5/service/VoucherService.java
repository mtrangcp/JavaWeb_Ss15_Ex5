package com.btvn.ex5.service;


import com.btvn.ex5.exception.VoucherException;
import com.btvn.ex5.model.User;
import com.btvn.ex5.model.UserVoucher;
import com.btvn.ex5.model.Voucher;
import com.btvn.ex5.repository.UserVoucherRepository;
import com.btvn.ex5.repository.VoucherRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final UserVoucherRepository userVoucherRepository;

    public VoucherService(
            VoucherRepository voucherRepository,
            UserVoucherRepository userVoucherRepository) {
        this.voucherRepository = voucherRepository;
        this.userVoucherRepository = userVoucherRepository;
    }

    @Transactional
    public void applyVoucher(Long userId, String code) {

        Voucher voucher = voucherRepository
                .findVoucherForUpdate(code)
                .orElseThrow(() ->
                        new VoucherException("Voucher không tồn tại"));

        if (!voucher.getStatus().equals("ACTIVE")) {
            throw new VoucherException("Voucher đã vô hiệu hóa");
        }

        if (voucher.getExpiredDate().isBefore(LocalDateTime.now())) {
            throw new VoucherException("Voucher đã hết hạn");
        }

        if (voucher.getRemainingQuantity() <= 0) {
            throw new VoucherException("Mã giảm giá đã hết lượt sử dụng");
        }

        if (userVoucherRepository.existsByUserIdAndVoucherId(
                userId, voucher.getId())) {
            throw new VoucherException(
                    "Bạn đã sử dụng voucher này rồi");
        }

        voucher.setRemainingQuantity(
                voucher.getRemainingQuantity() - 1);

        User user = new User();
        user.setId(userId);

        userVoucherRepository.save(
                new UserVoucher(user, voucher));
    }
}