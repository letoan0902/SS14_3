package org.example.ss14_3.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss14_3.dto.PurchaseResult;
import org.example.ss14_3.service.FlashSaleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class FlashSaleController {
    private final FlashSaleService flashSaleService;

    @GetMapping({"/", "/flash-sale"})
    public String flashSalePage(Model model) {
        model.addAttribute("product", flashSaleService.getFlashSaleProduct());
        model.addAttribute("orders", flashSaleService.getLatestOrders());
        return "flash-sale";
    }

    @PostMapping("/buy-now")
    public String buyNow(@RequestParam(defaultValue = "1") Integer quantity,
                         RedirectAttributes redirectAttributes) {
        PurchaseResult result = flashSaleService.buyIphone15(quantity);
        redirectAttributes.addFlashAttribute("success", result.isSuccess());
        redirectAttributes.addFlashAttribute("message", result.getMessage());
        redirectAttributes.addFlashAttribute("orderCode", result.getOrderCode());
        return "redirect:/flash-sale";
    }
}
