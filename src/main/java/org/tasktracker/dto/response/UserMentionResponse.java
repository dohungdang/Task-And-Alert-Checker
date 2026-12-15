package org.tasktracker.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.tasktracker.model.User;

@Getter
@Setter
public class UserMentionResponse {
    private String username;
    private String firstName;
    private String lastName;
    public UserMentionResponse(User user){
        this.username = user.getUsername();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
    }
}
