package com.spring.controller;
import com.spring.repository.ProductRepository;
import com.spring.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.io.File;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.spring.entity.Product;
import com.spring.entity.User;


@Controller
public class ProductController {

    private final UserRepository userRepository;

	@Autowired
    ProductRepository productRepository;

    ProductController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

	@GetMapping("/admin/add-product")
	public String addProductPage(Model model) {
		model.addAttribute("product", new Product());
		return "add-product";
	}
	
	@PostMapping("/admin/add-product")
	public String addProduct(
	        @Valid @ModelAttribute("product") Product product,
	        BindingResult result,
	        @RequestParam("productImage") MultipartFile file,
	        HttpSession session) {

	    User admin = (User) session.getAttribute("loggedUser");
	    if (admin == null) {
	        return "redirect:/login";
	    }
	    product.setAddedBy(admin);

	    if (result.hasErrors()) {
	        return "add-product";
	    }

	    try {
	        String uploadPath = "/var/app/current/uploads/";
	        File directory = new File(uploadPath);
	        if (!directory.exists()) {
	            directory.mkdirs();
	        }

	        if (!file.isEmpty()) {
	            String originalName = file.getOriginalFilename().replaceAll("\\s+", "_");
	            String fileName = System.currentTimeMillis() + "_" + originalName;
	            file.transferTo(new File(uploadPath + fileName));
	            product.setImage(fileName);
	        } else {
	            product.setImage("default.png");
	        }

	        productRepository.save(product);

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return "redirect:/products";
	}
	
	



	
	@GetMapping("/products")
	public String viewProducts(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "4") int size,
	        Model model) {

	    Pageable pageable = PageRequest.of(page, size);
	    Page<Product> productPage = productRepository.findAll(pageable);

	    model.addAttribute("productPage", productPage);
	    model.addAttribute("currentPage", page);
	    model.addAttribute("totalPages", productPage.getTotalPages());

	    return "products";
	}

	
	@GetMapping("/admin/update-product")
	public String updateProductPage(@RequestParam("id") int id, Model model) {
		 Product productById = productRepository.findById(id).orElse(null);
		if(productById==null) {
			model.addAttribute("error", "product not found");
			return "redirect:/admin/products";
		}
		model.addAttribute("product", productById);
		return "update-product";
	}
	
	@PostMapping("/admin/update-product")
	public String updateProduct(@ModelAttribute("product") Product product,
	                            @RequestParam("productImage") MultipartFile file) {

	    try {
	        //String uploadPath = "C:/ecommerce/uploads/";   //for localhost
	        String uploadPath = "/var/app/current/uploads/"; //for live server


	        // Create folder if not exists
	        File directory = new File(uploadPath);
	        if (!directory.exists()) {
	            directory.mkdirs();
	        }

	        // Fetch existing product to get old image
	        Product oldProduct = productRepository.findById(product.getId()).orElse(null);

	        if (oldProduct == null) {
	            return "redirect:/admin/products";
	        }

	        // If new image uploaded → save it
	        if (!file.isEmpty()) {
	            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
	            File saveFile = new File(uploadPath + fileName);
	            file.transferTo(saveFile);  // save new image

	            product.setImage(fileName);  // update image in DB
	        } else {
	            // No new image → keep the old image
	            product.setImage(oldProduct.getImage());
	        }

	        productRepository.save(product);

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return "redirect:/products";
	}
	
	
	@GetMapping("/product-details")
	public String productDetailsPage(@RequestParam int id, Model model) {
		Product byId = productRepository.findById(id).orElse(null);
		if(byId==null) {
			model.addAttribute("error", "No Product Found with ID : "+id);
		}
		model.addAttribute("product", byId);
		
		return "product-details";
	}
	
	@GetMapping("/admin/manage-products")
	public String manageProductPage(Model model, HttpSession session) {
		User admin = (User) session.getAttribute("loggedUser");
		List<Product> products = productRepository.findByAddedBy(admin);
		model.addAttribute("products", products);
		return "manage-products";
	}
	
	@GetMapping("/admin/delete-product")
	public String updateProductPage(@RequestParam("id") int id) {
		Product productById = productRepository.findById(id).orElse(null);
		if(productById==null) {
			return "redirect:/admin/manage-products";
		}
		productRepository.delete(productById);
	return "redirect:/admin/manage-products";
	}
	
	
}
