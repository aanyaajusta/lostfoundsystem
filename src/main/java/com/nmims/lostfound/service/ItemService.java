package com.nmims.lostfound.service;

import com.nmims.lostfound.model.Item;
import com.nmims.lostfound.model.User;
import com.nmims.lostfound.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public Item saveItem(Item item, MultipartFile image) throws IOException {
        if (image != null && !image.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path uploadPath = Paths.get(uploadDir);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Files.copy(image.getInputStream(), uploadPath.resolve(filename),
                    StandardCopyOption.REPLACE_EXISTING);
            item.setImagePath(filename);
        }
        return itemRepository.save(item);
    }

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public List<Item> getRecentItems() {
        return itemRepository.findTop8ByOrderByDateReportedDesc();
    }

    public Item getItemById(Long id) {
        return itemRepository.findById(id).orElse(null);
    }

    public List<Item> getItemsByUser(User user) {
        return itemRepository.findByUser(user);
    }

    public List<Item> searchItems(String keyword) {
        return itemRepository.search(keyword);
    }

    public List<Item> filterItems(Item.ItemType type, Item.Category category) {
        if (type != null && category != null) {
            return itemRepository.findByTypeAndCategory(type, category);
        } else if (type != null) {
            return itemRepository.findByType(type);
        } else if (category != null) {
            return itemRepository.findByCategory(category);
        }
        return itemRepository.findAll();
    }

    public long countByUserAndType(User user, Item.ItemType type) {
        return itemRepository.countByUserAndType(user, type);
    }

    public long countByUserAndStatus(User user, Item.Status status) {
        return itemRepository.countByUserAndStatus(user, status);
    }
}
