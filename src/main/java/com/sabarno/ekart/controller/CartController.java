package com.sabarno.ekart.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.CartItem;
import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.exception.ProductException;
import com.sabarno.ekart.request.AddItemRequest;
import com.sabarno.ekart.response.ApiResponse;
import com.sabarno.ekart.service.CartItemService;
import com.sabarno.ekart.service.CartService;
import com.sabarno.ekart.service.ProductService;
import com.sabarno.ekart.service.UserService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private CartItemService cartItemService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @GetMapping()
    public ResponseEntity<Cart> findUserCartHandler(@RequestHeader("Authorization") String jwt)throws Exception{

        User user = userService.getUserByJwtToken(jwt);

        Cart cart = cartService.findUserCart(user);

        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @PutMapping("/add")
    public ResponseEntity<CartItem> addItemToCart(
        @RequestBody AddItemRequest request,
        @RequestHeader("Authorization") String jwt
    ) throws ProductException, Exception{
        User user = userService.getUserByJwtToken(jwt);
        Product product = productService.getProductById(request.getProductId());

        CartItem item = cartService.addCartItem(user, product, request.getSize(), request.getQuantity());

        return new ResponseEntity<>(item, HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/item/{cartItemId}")
    public ResponseEntity<ApiResponse> deleteCartItemHandler(
        @PathVariable UUID cartItemId,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        cartItemService.deleteCartItem(user.getId(), cartItemId);

        ApiResponse res = new ApiResponse();
        res.setMessage("Item Removed from cart");

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/item/{cartItemId}")
    public ResponseEntity<CartItem> updateCartItemHandler(
        @PathVariable UUID cartItemId,
        @RequestBody CartItem cartItem,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        CartItem item = (cartItem.getQuantity() > 0) ? cartItemService.updateCartItem(user.getId(), cartItemId, cartItem) : null;

        return new ResponseEntity<>(item, HttpStatus.OK);
    }
}
