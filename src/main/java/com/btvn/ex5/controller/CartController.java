package com.btvn.ex5.controller;

import com.btvn.ex5.exception.VoucherException;
import com.btvn.ex5.service.VoucherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CartController {

    private final VoucherService voucherService;

    public CartController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @PostMapping("/cart/apply-voucher")
    public String applyVoucher(
            Long userId,
            String code,
            Model model) {

        try {
            voucherService.applyVoucher(userId, code);
            model.addAttribute(
                    "success",
                    "Áp dụng voucher thành công");

        } catch (VoucherException ex) {
            model.addAttribute(
                    "error",
                    ex.getMessage());

        } catch (Exception ex) {
            model.addAttribute(
                    "error",
                    "Hệ thống bận, vui lòng thử lại");
        }

        return "cart";
    }
}