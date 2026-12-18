package org.example.telegrambotwb.component.subscription;

import org.example.telegrambotwb.dto.callback.subscription.SubscriptionCallbackDto;
import org.example.telegrambotwb.entity.ReportType;
import org.example.telegrambotwb.entity.subscription.SellerReportSubscription;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.*;

import static org.example.telegrambotwb.config.bot.BotCommands.*;


@Component
public class MenuSubscription {

    public InlineKeyboardMarkup createMenuSubscription(Map<String, List<SellerReportSubscription>> subscriptions){

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        if(!subscriptions.isEmpty()){

            subscriptions.forEach((sellerName, sellerSubscriptions) -> {

                List<InlineKeyboardButton> sellerMenuBar = new ArrayList<>();
                Set<ReportType> activeReportType = new HashSet<>();

                Long chatId = sellerSubscriptions.getFirst().getChatId();
                UUID sellerId = sellerSubscriptions.getFirst().getSellerId();

                SubscriptionCallbackDto callbackDto = new SubscriptionCallbackDto(chatId, sellerId);
                String encodedDto = callbackDto.toBase64();

                sellerMenuBar.add(InlineKeyboardButton.builder().text(sellerName).callbackData(SELLER_SUBSCRIPTION_REPORT_PREFIX + ":" + encodedDto).build());

                for (SellerReportSubscription subscription : sellerSubscriptions){

                    if(subscription.getReportType() != null){
                        activeReportType.add(subscription.getReportType());
                    }

                }

                for(ReportType reportType: List.of(ReportType.DAILY, ReportType.WEEKLY)){

                    boolean isActive = activeReportType.contains(reportType);

                    String prefix = (reportType == ReportType.DAILY) ? DAILY_SUBSCRIPTION_REPORT_PREFIX : WEEKLY_SUBSCRIPTION_REPORT_PREFIX;
                    String baseLabel = (reportType == ReportType.DAILY) ? "Ежедневные" : "Еженедельные";
                    String buttonText = isActive ? "✅ " + baseLabel : baseLabel;


                    sellerMenuBar.add(InlineKeyboardButton
                            .builder()
                            .text(buttonText)
                            .callbackData(prefix + ":" + encodedDto).build());

                }

                buttons.add(sellerMenuBar);
            });

        }

        buttons.add(List.of(InlineKeyboardButton
                        .builder()
                        .text("Добавить селлера")
                        .callbackData(ADD_SELLER_REPORT_SUBSCRIPTION_PREFIX)
                        .build()
        ));

        markupInline.setKeyboard(buttons);

        return markupInline;

    }

}
