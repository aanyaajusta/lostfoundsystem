package com.nmims.lostfound.controller;

import com.nmims.lostfound.model.Item;
import com.nmims.lostfound.model.User;
import com.nmims.lostfound.service.ItemService;
import com.nmims.lostfound.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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

    // ✅ DASHBOARD (ONLY HERE)
    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());

        model.addAttribute("userName", user.getName());
        model.addAttribute("userItems", itemService.getItemsByUser(user));
        model.addAttribute("lostCount", itemService.countByUserAndType(user, Item.ItemType.LOST));
        model.addAttribute("foundCount", itemService.countByUserAndType(user, Item.ItemType.FOUND));
        model.addAttribute("pendingCount", itemService.countByUserAndStatus(user, Item.Status.ACTIVE));
        model.addAttribute("claimedCount", itemService.countByUserAndStatus(user, Item.Status.CLAIMED));

        return "dashboard";
    }

    // ✅ REPORT LOST
    @GetMapping("/report-lost")
    public String reportLostPage() {
        return "report-lost";
    }

    @PostMapping("/report-lost")
    public String reportLost(@RequestParam String name,
                             @RequestParam String category,
                             @RequestParam String description,
                             @RequestParam String location,
                             @RequestParam LocalDate dateLost,
                             @RequestParam(required = false) MultipartFile image,
                             @RequestParam(required = false) String contactPhone,
                             @RequestParam(required = false) String contactEmail,
                             Principal principal) throws Exception {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());

        Item item = new Item();
        item.setName(name);
        item.setCategory(Item.Category.valueOf(category.toUpperCase()));
        item.setDescription(description);
        item.setLocation(location);
        item.setDateOccurred(dateLost);
        item.setContactPhone(contactPhone);
        item.setContactEmail(contactEmail);
        item.setType(Item.ItemType.LOST);
        item.setUser(user);

        itemService.saveItem(item, image);

        return "redirect:/dashboard?success";
    }

    // ✅ REPORT FOUND
    @GetMapping("/report-found")
    public String reportFoundPage() {
        return "report-found";
    }

    @PostMapping("/report-found")
    public String reportFound(@RequestParam String name,
                              @RequestParam String category,
                              @RequestParam String description,
                              @RequestParam String location,
                              @RequestParam LocalDate dateFound,
                              @RequestParam String currentLocation,
                              @RequestParam(required = false) MultipartFile image,
                              @RequestParam(required = false) String contactPhone,
                              Principal principal) throws Exception {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(principal.getName());

        Item item = new Item();
        item.setName(name);
        item.setCategory(Item.Category.valueOf(category.toUpperCase()));
        item.setDescription(description);
        item.setLocation(location);
        item.setDateOccurred(dateFound);
        item.setCurrentLocation(currentLocation);
        item.setContactPhone(contactPhone);
        item.setType(Item.ItemType.FOUND);
        item.setUser(user);

        itemService.saveItem(item, image);

        return "redirect:/dashboard?success";
    }

    // ✅ BROWSE (ONLY ONE — NO DUPLICATES ANYWHERE)
    @GetMapping("/browse")
    public String browse(@RequestParam(required = false) String search,
                         @RequestParam(required = false) String type,
                         @RequestParam(required = false) String category,
                         @RequestParam(defaultValue = "newest") String sort,
                         Model model) {

        List<Item> items;

        try {
            if (search != null && !search.isEmpty()) {
                items = itemService.searchItems(search);
            } else {
                Item.ItemType itemType = (type != null && !type.isEmpty())
                        ? Item.ItemType.valueOf(type.toUpperCase()) : null;

                Item.Category itemCategory = (category != null && !category.isEmpty())
                        ? Item.Category.valueOf(category.toUpperCase()) : null;

                items = itemService.filterItems(itemType, itemCategory);
            }
        } catch (Exception e) {
            items = itemService.getAllItems(); // fallback
        }

        model.addAttribute("items", items);
        model.addAttribute("search", search);
        model.addAttribute("type", type);
        model.addAttribute("category", category);
        model.addAttribute("sort", sort);

        return "browse";
    }

    // ✅ ITEM DETAILS
    @GetMapping("/item/{id}")
    public String itemDetails(@PathVariable Long id, Model model) {
        Item item = itemService.getItemById(id);
        if (item == null) {
            return "redirect:/browse";
        }
        model.addAttribute("item", item);
        return "item-details";
    }

    // ✅ API
    @GetMapping("/api/items/recent")
    @ResponseBody
    public ResponseEntity<List<Item>> getRecentItems() {
        return ResponseEntity.ok(itemService.getRecentItems());
    }
}