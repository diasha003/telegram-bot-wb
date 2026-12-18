package org.example.telegrambotwb.entity.subscription;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Table(name = "chat_seller")
@Entity
@Data
public class ChatSeller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "chat_id", nullable = false)
    @NotNull
    private Long chatId;


    @Column(name = "seller_id", nullable = false)
    @NotNull
    private UUID sellerId;

    @Column(name = "seller_name", nullable = false)
    @NotNull
    private String sellerName;

    public ChatSeller(){

    }


    public ChatSeller(Long chatId, UUID sellerId, String sellerName){
        this.chatId = chatId;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
    }

}
