package org.tasktracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tasktracker.dto.response.UserMentionResponse;
import org.tasktracker.service.UserService;
import org.tasktracker.service.UserServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/mentions")
    public ResponseEntity<List<UserMentionResponse>> getMentions(@RequestParam(
            value = "query", defaultValue = "") String query
    ) {
        // Logic to retrieve mentions for the authenticated user
        List<UserMentionResponse> mentions = userService.getUserMentions(query);
        return ResponseEntity.ok(mentions);
    }

//    @GetMapping("/{userId}")
//    public ResponseEntity<User> getUser(@PathVariable int userId) {
//        User user = UserService.getUser(userId);
//        return ResponseEntity.ok(user);
//    }
}

