package com.nmims.lostfound.controller;

import com.nmims.lostfound.model.Item;
import com.nmims.lostfound.model.User;
import com.nmims.lostfound.service.ItemService;
import com.nmims.lostfound.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class ItemController {

    @Autowired
    private ItemService itemService;

    @Autowired
    private UserService userService;

    // ---------------- DASHBOARD ----------------
    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("userName", user.getName());
        model.addAttribute("userItems", itemService.getItemsByUser(user));

        model.addAttribute("lostCount",
                itemService.countByUserAndType(user, Item.ItemType.LOST));

        model.addAttribute("foundCount",
                itemService.countByUserAndType(user, Item.ItemType.FOUND));

        return "dashboard";
    }

    // ---------------- REPORT LOST PAGE ----------------
    @GetMapping("/report-lost")
    public String reportLostPage() {
        return "report-lost";
    }

    // ---------------- SUBMIT LOST ----------------
    @PostMapping("/report-lost")
    public String submitLost(
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam String location,
            @RequestParam String contactPhone,
            @RequestParam(required = false) String contactEmail,
            @RequestParam(required = false) LocalDate dateOccurred,
            @RequestParam(required = false) MultipartFile image,
            Principal principal
    ) {

        try {
            if (principal == null) return "redirect:/login";

            User user = userService.findByEmail(principal.getName());

            Item item = new Item();
            item.setName(name);
            item.setDescription(description);
            item.setLocation(location);
            item.setContactPhone(contactPhone);
            item.setContactEmail(contactEmail);

            item.setType(Item.ItemType.LOST);

            // SAFE ENUM HANDLING (prevents crash = NO WHITE LABEL ERROR)
            try {
                item.setCategory(Item.Category.valueOf(category));
            } catch (Exception e) {
                item.setCategory(Item.Category.OTHER);
            }

            item.setDateOccurred(dateOccurred != null ? dateOccurred : LocalDate.now());
            item.setUser(user);

            itemService.saveItem(item, image);

            return "redirect:/success";

        } catch (Exception e) {
            return "redirect:/dashboard?error";
        }
    }

    // ---------------- REPORT FOUND PAGE ----------------
    @GetMapping("/report-found")
    public String reportFoundPage() {
        return "report-found";
    }

    // ---------------- SUBMIT FOUND ----------------
    @PostMapping("/report-found")
    public String submitFound(
            @RequestParam String name,
            @RequestParam String category,
            @RequestParam String description,
            @RequestParam String location,
            @RequestParam String contactPhone,
            @RequestParam(required = false) LocalDate dateOccurred,
            @RequestParam(required = false) MultipartFile image,
            Principal principal
    ) {

        try {
            if (principal == null) return "redirect:/login";

            User user = userService.findByEmail(principal.getName());

            Item item = new Item();
            item.setName(name);
            item.setDescription(description);
            item.setLocation(location);
            item.setContactPhone(contactPhone);

            item.setType(Item.ItemType.FOUND);

            try {
                item.setCategory(Item.Category.valueOf(category));
            } catch (Exception e) {
                item.setCategory(Item.Category.OTHER);
            }

            item.setDateOccurred(dateOccurred != null ? dateOccurred : LocalDate.now());
            item.setUser(user);

            itemService.saveItem(item, image);

            return "redirect:/success";

        } catch (Exception e) {
            return "redirect:/dashboard?error";
        }
    }

    // ---------------- BROWSE ----------------
    @GetMapping("/browse")
    public String browse(Model model) {

        List<Item> items = itemService.getAllItems();
        model.addAttribute("items", items);

        return "browse";
    }

    // ---------------- ITEM DETAILS ----------------
    @GetMapping("/item/{id}")
    public String itemDetails(@PathVariable Long id, Model model) {

        Item item = itemService.getItemById(id);

        if (item == null) {
            return "redirect:/browse";
        }

        model.addAttribute("item", item);
        return "item-details";
    }

    // ---------------- SUCCESS PAGE ----------------
    @GetMapping("/success")
    public String success() {
        return "success";
    }
}
