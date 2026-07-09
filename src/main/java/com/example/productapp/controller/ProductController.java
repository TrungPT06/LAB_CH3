package com.example.productapp.controller;

import com.example.productapp.model.Product;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final List<Product> products = new ArrayList<>();
    private int nextId = 3;

    public ProductController() {
        products.add(new Product(1, "Laptop", 15000000));
        products.add(new Product(2, "Mouse", 250000));
    }

    // ==================== LẤY DANH SÁCH TẤT CẢ SẢN PHẨM ====================
    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", products);
        model.addAttribute("keyword", "");
        return "products";
    }

    // ==================== TÌM KIẾM SẢN PHẨM THEO TÊN ====================
    @GetMapping("/search")
    public String searchProducts(@RequestParam(value = "keyword", defaultValue = "") String keyword,
                                  Model model) {
        List<Product> result = products.stream()
                .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
        model.addAttribute("products", result);
        model.addAttribute("keyword", keyword);
        return "products";
    }

    // ==================== FORM THÊM SẢN PHẨM ====================
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        return "add-product";
    }

    // ==================== THÊM SẢN PHẨM ====================
    @PostMapping("/add")
    public String addProduct(
            @Valid @ModelAttribute Product product,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "add-product";
        }
        product.setId(nextId++);
        products.add(product);
        return "redirect:/products";
    }

    // ==================== XEM CHI TIẾT SẢN PHẨM ====================
    @GetMapping("/{id}")
    public String productDetail(@PathVariable int id, Model model) {
        Product product = products.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
        model.addAttribute("product", product);
        return "product-detail";
    }

    // ==================== FORM SỬA/CẬP NHẬT SẢN PHẨM ====================
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        Product product = products.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
        if (product == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        return "edit-product";
    }

    // ==================== CẬP NHẬT SẢN PHẨM ====================
    @PostMapping("/edit/{id}")
    public String updateProduct(
            @PathVariable int id,
            @Valid @ModelAttribute Product updatedProduct,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            updatedProduct.setId(id);
            model.addAttribute("product", updatedProduct);
            return "edit-product";
        }
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == id) {
                updatedProduct.setId(id);
                products.set(i, updatedProduct);
                break;
            }
        }
        return "redirect:/products";
    }

    // ==================== XÓA SẢN PHẨM ====================
    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable int id) {
        products.removeIf(p -> p.getId() == id);
        return "redirect:/products";
    }
}