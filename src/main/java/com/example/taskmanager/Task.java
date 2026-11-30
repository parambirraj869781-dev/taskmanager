package com.example.taskmanager;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Title must not be empty")
    private String title;
    private boolean done;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    public Task(){

    }
    public Task(Long id, String title, boolean done){
        this.id=id;
        this.title=title;
        this.done=done;
    }
    public Long getId(){
        return id;
    }

    public String getTitle(){
        return title;
    }

    public boolean isDone(){
        return done;
    }
    public void setId(Long id){
        this.id=id;
    }
    public void setTitle(String title){
        this.title=title;
    }
    public void setDone(boolean done){
        this.done=done;
    }
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
