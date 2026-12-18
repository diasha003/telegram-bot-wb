package org.example.telegrambotwb.component.calendar;

import lombok.RequiredArgsConstructor;
import org.example.telegrambotwb.dto.callback.calendar.CalendarDateCallbackDto;
import org.example.telegrambotwb.dto.callback.calendar.CalendarCallbackDto;
import org.example.telegrambotwb.dto.callback.calendar.CalendarWeekPeriodCallbackDto;
import org.example.telegrambotwb.entity.subscription.ChatSeller;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

import static org.example.telegrambotwb.config.bot.BotCommands.*;

@Component
@RequiredArgsConstructor
public class TelegramCalendar {
    private  List<InlineKeyboardButton> createNavigationMenuCalendar(Integer year, Integer month, Integer showWeekList, String types){

        CalendarCallbackDto calendarCallbackDto = new CalendarCallbackDto(year, month, showWeekList);

        String resultPrev = "weeks".equals(types) ? PREV_PREFIX_WEEKS : PREV_PREFIX_DAYS;
        String resultNext = "weeks".equals(types) ? NEXT_PREFIX_WEEKS : NEXT_PREFIX_DAYS;
        String resultIgnore = IGNORE_PREFIX + ":" + calendarCallbackDto.toBase64();

        return List.of(
                InlineKeyboardButton.builder().text("⬅️").callbackData(resultPrev+ ":" + calendarCallbackDto.toBase64()).build(),
                InlineKeyboardButton.builder().text(YearMonth.of(year,month).getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + YearMonth.of(year,month).getYear()).callbackData(resultIgnore).build(),
                InlineKeyboardButton.builder().text("➡️").callbackData(resultNext + ":" + calendarCallbackDto.toBase64()).build()
        );

    }

    private  InlineKeyboardButton createFooterCalendar(Integer year, Integer month, Integer showWeekList, String types){

        CalendarCallbackDto calendarCallbackCancelDto = new CalendarCallbackDto(year, month, showWeekList);
        String resultCancel = "weeks".equals(types) ? CANCEL_PREFIX_WEEKS : CANCEL_PREFIX_DAYS;

        return InlineKeyboardButton.builder()
                .text("❌")
                .callbackData(resultCancel + ":" + calendarCallbackCancelDto.toBase64())
                .build();

    }

    private  InlineKeyboardButton createHeaderCalendar(String resultPeriod, String dropDownText){

        return InlineKeyboardButton.builder().text(dropDownText).callbackData(resultPeriod).build();

    }

    public InlineKeyboardMarkup createWeeksCalendar(Integer year, Integer month, Integer showWeekList) {

        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        CalendarCallbackDto calendarCallbackPeriodDto = new CalendarCallbackDto(year, month, showWeekList);
        String result_1 = TOGGLE_WEEKS_PREFIX + ":" + calendarCallbackPeriodDto.toBase64();

        String dropDownText = showWeekList == 1 ? "\uD83D\uDD3D Выберите неделю ниже:" : "Выбрать неделю:";
        buttons.add(List.of(createHeaderCalendar(result_1, dropDownText)));

        //list of weeks
        int countDaysOfMonth = YearMonth.of(year,month).lengthOfMonth();
        double countWeeksOfMonth = (int) Math.ceil(countDaysOfMonth/7.0);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate firstDayOfWeek = LocalDate.of(year, month, 1);
        LocalDate startDayOfWeekOfMonth = firstDayOfWeek.with(DayOfWeek.MONDAY);
        Calendar calendar = Calendar.getInstance();

        if ( showWeekList == 1 ) {

            for (int i=0; i < countWeeksOfMonth ; i++){
                LocalDate startDayOfWeek = startDayOfWeekOfMonth.plusWeeks(i);
                LocalDate endDayOfWeek = startDayOfWeek.plusDays(6);

                Instant instant = Instant.from(startDayOfWeek.atStartOfDay(ZoneId.of("GMT")));
                calendar.setTime(Date.from(instant));

                CalendarWeekPeriodCallbackDto calendarWeekPeriodCallbackDto = new CalendarWeekPeriodCallbackDto(startDayOfWeek, endDayOfWeek);
                String result = WEEK_PREFIX + ":" + calendarWeekPeriodCallbackDto.toBase64();

                String buttonText = calendar.get(Calendar.WEEK_OF_YEAR) + " неделя (" + startDayOfWeek.format(formatter) + " - " + endDayOfWeek.format(formatter) + ")";
                buttons.add(List.of(
                        InlineKeyboardButton.builder()
                                .text(buttonText)
                                .callbackData(result)
                                .build()));
            }

        }

        buttons.add(createNavigationMenuCalendar(year, month, showWeekList, "weeks"));
        buttons.add(List.of(createFooterCalendar(year, month, showWeekList, "weeks")));

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        markupInline.setKeyboard(buttons);

        return markupInline;

    }

    public InlineKeyboardMarkup createDaysCalendar(Integer year, Integer month, Integer showWeekList){

        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        CalendarCallbackDto calendarCallbackPeriodDto = new CalendarCallbackDto(year, month, showWeekList);
        String resultPeriod = TOGGLE_DAYS_PREFIX + ":" + calendarCallbackPeriodDto.toBase64();

        String dropDownText = showWeekList == 1 ? "\uD83D\uDD3D Выберите день ниже:" : "Выбрать день:";
        buttons.add(List.of(createHeaderCalendar(resultPeriod, dropDownText)));

        //list of days

        YearMonth yearMonth = YearMonth.of(year,month);
        int countDaysOfMonth = yearMonth.lengthOfMonth();
        int offset = yearMonth.atDay(1).getDayOfWeek().getValue()-1;

        int totalCells = offset + countDaysOfMonth;
        int countWeeksOfMonth = (int) Math.ceil(totalCells/7.0);

        int day = 1;

        if (showWeekList == 1){

            List<String> weekDayLabels = List.of("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс");
            List<InlineKeyboardButton> headerRow = new ArrayList<>();
            for (String label : weekDayLabels) {
                headerRow.add(
                        InlineKeyboardButton.builder()
                                .text(label)
                                .callbackData("IGNORE")
                                .build()
                );
            }
            buttons.add(headerRow);


            for(int weekNumber=0; weekNumber <countWeeksOfMonth; weekNumber++ ){

                List<InlineKeyboardButton> daysWeekButton = new ArrayList<>();

                for(int dayOfWeek = 0; dayOfWeek < 7; dayOfWeek++){

                    int dayOfMonth = weekNumber*7 + dayOfWeek;

                    if(day > countDaysOfMonth || dayOfMonth < offset){

                        daysWeekButton.add(
                                InlineKeyboardButton.builder()
                                        .text(String.valueOf("  ")).
                                        callbackData(IGNORE_PREFIX)
                                        .build());

                    } else {

                        CalendarDateCallbackDto calendarDataCallbackDtoCallbackDto = new CalendarDateCallbackDto(LocalDate.of(year, month, day));
                        String result = DAY_PREFIX + ":" + calendarDataCallbackDtoCallbackDto.toBase64();

                        daysWeekButton.add(InlineKeyboardButton.builder().
                                text(String.valueOf(day))
                                .callbackData(result)
                                .build());
                        day++;

                    }

                }

                buttons.add(daysWeekButton);

            }

        }

        buttons.add(createNavigationMenuCalendar(year, month, showWeekList, "days"));
        buttons.add(List.of(createFooterCalendar(year, month, showWeekList, "days")));

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        markupInline.setKeyboard(buttons);

        return markupInline;


    }

    public InlineKeyboardMarkup createListChatSellerSubscriptions (List<ChatSeller> subChatSellers) {

        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        for(ChatSeller chatSeller: subChatSellers){
            buttons.add(List.of(
                    button(chatSeller.getSellerName(), IGNORE_PREFIX),
                    button("❌", IGNORE_PREFIX)
            ));
        }

        buttons.add(List.of(button("Добавить селлера", ADD_CHAT_SELLER_SUBSCRIPTION_PREFIX)));

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        markupInline.setKeyboard(buttons);

        return markupInline;
    }

    private static InlineKeyboardButton button(String text, String callbackData) {
        return InlineKeyboardButton.builder()
                .text(text)
                .callbackData(callbackData)
                .build();
    }

}
