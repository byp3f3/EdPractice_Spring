package com.example.project2.controller;

import com.example.project2.entity.Category;
import com.example.project2.entity.Product;
import com.example.project2.entity.ProductAttribute;
import com.example.project2.entity.ProductImage;
import com.example.project2.service.CategoryService;
import com.example.project2.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    
    @Value("${upload.path}")
    private String uploadPath;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listProducts(@RequestParam(required = false) String success, 
                              @RequestParam(required = false) String error,
                              Model model, Authentication authentication) {
        model.addAttribute("products", productService.findAllWithImagesAndAttributes());
        
        // Add success or error messages if present
        if (success != null) {
            model.addAttribute("successMessage", "Операция выполнена успешно!");
        }
        if (error != null) {
            model.addAttribute("errorMessage", "Произошла ошибка!");
        }
        
        // Add authentication attributes
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "products/list";
    }

    @GetMapping("/{id}")
    public String viewProduct(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Product> productOpt = productService.findById(id);
        if (productOpt.isPresent()) {
            model.addAttribute("product", productOpt.get());
            
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            
            return "products/view";
        } else {
            return "redirect:/products?error=true";
        }
    }

    @GetMapping("/create")
    public String createProductForm(Model model, Authentication authentication) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        // Add authentication attributes
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "products/create";
    }

    @PostMapping("/create")
    public String createProduct(@Valid @ModelAttribute("product") Product product, 
                               BindingResult bindingResult, 
                               @RequestParam(required = false) List<MultipartFile> imageFiles,
                               @RequestParam(required = false) List<String> isMainImage,
                               @RequestParam(required = false) List<String> attributeNames,
                               @RequestParam(required = false) List<String> attributeValues,
                               Model model, 
                               RedirectAttributes redirectAttributes,
                               Authentication authentication) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            return "products/create";
        }

        // Set timestamps
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        // Ensure price is not null
        if (product.getPrice() == null) {
            product.setPrice(BigDecimal.ZERO);
        }

        // Handle product images
        if (imageFiles != null && !imageFiles.isEmpty()) {
            for (int i = 0; i < imageFiles.size(); i++) {
                MultipartFile file = imageFiles.get(i);
                if (file != null && !file.isEmpty()) {
                    try {
                        // Create upload directory if it doesn't exist
                        Path uploadDir = Paths.get(uploadPath);
                        if (!Files.exists(uploadDir)) {
                            Files.createDirectories(uploadDir);
                        }
                        
                        // Generate unique filename
                        String originalFilename = file.getOriginalFilename();
                        String extension = "";
                        if (originalFilename != null && originalFilename.contains(".")) {
                            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                        }
                        String fileName = UUID.randomUUID().toString() + extension;
                        
                        // Save file
                        Path filePath = uploadDir.resolve(fileName);
                        Files.copy(file.getInputStream(), filePath);
                        
                        ProductImage image = new ProductImage();
                        image.setProduct(product);
                        image.setImagePath("/uploads/" + fileName);
                        
                        // Check if this image is marked as main
                        boolean isMain = isMainImage != null && isMainImage.contains(String.valueOf(i));
                        image.setIsMain(isMain);
                        
                        product.getImages().add(image);
                    } catch (IOException e) {
                        // Handle file upload error
                        model.addAttribute("fileUploadError", "Ошибка загрузки файла: " + e.getMessage());
                        model.addAttribute("categories", categoryService.findAll());
                        return "products/create";
                    }
                }
            }
        }

        // Handle product attributes
        if (attributeNames != null && attributeValues != null && 
            !attributeNames.isEmpty() && !attributeValues.isEmpty() &&
            attributeNames.size() == attributeValues.size()) {
            for (int i = 0; i < attributeNames.size(); i++) {
                if (attributeNames.get(i) != null && !attributeNames.get(i).trim().isEmpty() &&
                    attributeValues.get(i) != null && !attributeValues.get(i).trim().isEmpty()) {
                    ProductAttribute attribute = new ProductAttribute();
                    attribute.setProduct(product);
                    attribute.setAttributeName(attributeNames.get(i).trim());
                    attribute.setAttributeValue(attributeValues.get(i).trim());
                    product.getAttributes().add(attribute);
                }
            }
        }

        productService.save(product);
        redirectAttributes.addAttribute("success", "true");
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            model.addAttribute("categories", categoryService.findAll());
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            return "products/edit";
        } else {
            return "redirect:/products?error=true";
        }
    }

    @PostMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, @Valid @ModelAttribute("product") Product product, 
                             BindingResult bindingResult, 
                             @RequestParam(required = false) List<MultipartFile> imageFiles,
                             @RequestParam(required = false) List<String> isMainImage,
                             @RequestParam(required = false) List<String> attributeNames,
                             @RequestParam(required = false) List<String> attributeValues,
                             @RequestParam(required = false) List<Long> deleteImageIds, // Add this parameter
                             Model model, 
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        // Load the existing product from database to preserve images
        Optional<Product> existingProductOpt = productService.findById(id);
        if (!existingProductOpt.isPresent()) {
            return "redirect:/products?error=true";
        }
        
        Product existingProduct = existingProductOpt.get();
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            // Preserve existing images and attributes for the form
            product.setImages(existingProduct.getImages());
            product.setAttributes(existingProduct.getAttributes());
            return "products/edit";
        }

        // Handle image deletion first
        if (deleteImageIds != null && !deleteImageIds.isEmpty()) {
            // Remove images from product and delete files
            List<ProductImage> imagesToRemove = existingProduct.getImages().stream()
                .filter(image -> deleteImageIds.contains(image.getId()))
                .collect(Collectors.toList());
            
            for (ProductImage image : imagesToRemove) {
                // Delete the file from the filesystem
                deleteImageFile(image);
                
                // Remove from product
                existingProduct.removeImage(image);
            }
        }

        // Update the existing product with new data
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStockQuantity(product.getStockQuantity());
        existingProduct.setCategory(product.getCategory());
        
        // Set timestamps
        existingProduct.setUpdatedAt(LocalDateTime.now());
        
        // Ensure price is not null
        if (existingProduct.getPrice() == null) {
            existingProduct.setPrice(BigDecimal.ZERO);
        }

        // Handle new product images (only add new ones)
        if (imageFiles != null && !imageFiles.isEmpty()) {
            for (int i = 0; i < imageFiles.size(); i++) {
                MultipartFile file = imageFiles.get(i);
                if (file != null && !file.isEmpty()) {
                    try {
                        // Create upload directory if it doesn't exist
                        Path uploadDir = Paths.get(uploadPath);
                        if (!Files.exists(uploadDir)) {
                            Files.createDirectories(uploadDir);
                        }
                        
                        // Generate unique filename
                        String originalFilename = file.getOriginalFilename();
                        String extension = "";
                        if (originalFilename != null && originalFilename.contains(".")) {
                            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                        }
                        String fileName = UUID.randomUUID().toString() + extension;
                        
                        // Save file
                        Path filePath = uploadDir.resolve(fileName);
                        Files.copy(file.getInputStream(), filePath);
                        
                        ProductImage image = new ProductImage();
                        image.setProduct(existingProduct);
                        image.setImagePath("/uploads/" + fileName);
                        
                        // Check if this image is marked as main
                        boolean isMain = isMainImage != null && isMainImage.contains(String.valueOf(existingProduct.getImages().size() + i));
                        image.setIsMain(isMain);
                        
                        existingProduct.getImages().add(image);
                    } catch (IOException e) {
                        // Handle file upload error
                        model.addAttribute("fileUploadError", "Ошибка загрузки файла: " + e.getMessage());
                        model.addAttribute("categories", categoryService.findAll());
                        // Preserve existing images and attributes for the form
                        product.setImages(existingProduct.getImages());
                        product.setAttributes(existingProduct.getAttributes());
                        return "products/edit";
                    }
                }
            }
        }

        // Handle product attributes (replace all existing attributes with new ones)
        existingProduct.getAttributes().clear();
        if (attributeNames != null && attributeValues != null && 
            !attributeNames.isEmpty() && !attributeValues.isEmpty() &&
            attributeNames.size() == attributeValues.size()) {
            for (int i = 0; i < attributeNames.size(); i++) {
                if (attributeNames.get(i) != null && !attributeNames.get(i).trim().isEmpty() &&
                    attributeValues.get(i) != null && !attributeValues.get(i).trim().isEmpty()) {
                    ProductAttribute attribute = new ProductAttribute();
                    attribute.setProduct(existingProduct);
                    attribute.setAttributeName(attributeNames.get(i).trim());
                    attribute.setAttributeValue(attributeValues.get(i).trim());
                    existingProduct.getAttributes().add(attribute);
                }
            }
        }
        
        productService.save(existingProduct);
        redirectAttributes.addAttribute("success", "true");
        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteById(id);
        redirectAttributes.addAttribute("success", "true");
        return "redirect:/products";
    }
    
    // Add endpoint for deleting a single image
    @PostMapping("/delete-image/{imageId}")
    @ResponseBody
    public String deleteProductImage(@PathVariable Long imageId) {
        // This would be implemented in a service layer in a real application
        return "Image deletion would be implemented here";
    }
    
    // Add helper method for deleting image files
    private void deleteImageFile(ProductImage image) {
        try {
            String imagePath = image.getImagePath();
            if (imagePath != null && imagePath.startsWith("/uploads/")) {
                String fileName = imagePath.substring("/uploads/".length());
                Path filePath = Paths.get(uploadPath, fileName);
                Files.deleteIfExists(filePath);
            }
        } catch (IOException e) {
            // Log the error but don't stop the process
            e.printStackTrace();
        }
    }
}