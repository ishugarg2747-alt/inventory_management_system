package com.example.inventory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

@Controller
public class ProductController {

    @Autowired
    ProductService service;

    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("products", service.getAll());
        return "dashboard";
    }

    // ADD PRODUCT
    @PostMapping("/add")
    public String addProduct(@RequestParam String name,
                             @RequestParam String category,
                             @RequestParam int mrp,
                             @RequestParam int buyPrice,
                             @RequestParam int stock,
                             @RequestParam(required = false) Integer minStock,
                             @RequestParam(required = false) String mfgDate,
                             @RequestParam(required = false) String expiryDate) {

        if(minStock == null) minStock = 1;

        // avoid null issues
        if(mfgDate == null || mfgDate.isEmpty()) mfgDate = null;
        if(expiryDate == null || expiryDate.isEmpty()) expiryDate = null;

        Product p = new Product();
        p.name = name;
        p.category = category;
        p.mrp = mrp;
        p.buyPrice = buyPrice;
        p.stock = stock;
        p.minStock = minStock;
        p.mfgDate = mfgDate;
        p.expiryDate = expiryDate;

        service.add(p);

        return "redirect:/dashboard"; 
    }

    // INCREASE STOCK
    @GetMapping("/increase/{id}")
    public String increase(@PathVariable int id){
        service.increase(id);
        return "redirect:/dashboard";
    }

    // SELL
    @GetMapping("/sell/{id}")
    public String sell(@PathVariable int id){
        service.sell(id);
        return "redirect:/dashboard";
    }

    // CANCEL
    @GetMapping("/cancel/{id}")
    public String cancel(@PathVariable int id){
        service.cancel(id);
        return "redirect:/dashboard";
    }

    // DELETE
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id){
        service.delete(id);
        return "redirect:/dashboard";
    }
}