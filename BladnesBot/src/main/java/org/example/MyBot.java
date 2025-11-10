package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.*;

public class MyBot extends TelegramLongPollingBot {

    private final MyBotService service = new MyBotService(this);
    private final OrderManager orderManager = new OrderManager();
    private final Map<String, CatalogItem> catalog = new HashMap<>();

    public MyBot() {
        initCatalog();
    }

    @Override
    public String getBotUsername() {
        return "Bladnes_shopBOT"; // change to your bot username
    }

    @Override
    public String getBotToken() {
        return "7980371094:AAEMjiSiMh23xJxujhJwg04c59Rhi8_20Cs"; // change to your token
    }

    private void initCatalog() {
        // цены
        catalog.put("long_white", new CatalogItem("Лонгслив Белый", 850000, "https://basket-15.wbcontent.net/vol2190/part219030/219030417/images/big/1.webp"));
        catalog.put("long_black", new CatalogItem("Лонгслив Чёрный", 690000, "https://basket-15.wbcontent.net/vol2224/part222450/222450479/images/big/1.webp"));
        catalog.put("long_design", new CatalogItem("Лонгслив Дизайн", 589000, "https://basket-15.wbcontent.net/vol2314/part231451/231451692/images/big/1.webp"));
        catalog.put("pants_gray", new CatalogItem("Штаны Чёрные", 1000000, "https://basket-16.wbcontent.net/vol2414/part241438/241438966/images/big/1.webp"));
        catalog.put("pants_black", new CatalogItem("Штаны Чёрные", 970000, "https://basket-26.wbcontent.net/vol4585/part458538/458538166/images/big/1.webp"));
        catalog.put("hudi_white", new CatalogItem("Худи Белое", 680000, "https://basket-17.wbcontent.net/vol2623/part262354/262354828/images/big/1.webp"));
        catalog.put("hudi_black", new CatalogItem("Худи Чёрное", 600000, "https://basket-16.wbcontent.net/vol2598/part259852/259852856/images/big/1.webp"));
        catalog.put("popular_hudi", new CatalogItem("Худи Популярное", 700000, "https://basket-13.wbcontent.net/vol1980/part198042/198042256/images/big/1.webp"));
        catalog.put("popular_pants", new CatalogItem("Штаны Популярные", 1000000, "https://basket-26.wbcontent.net/vol4585/part458538/458538166/images/big/1.webp"));
        catalog.put("sale_long", new CatalogItem("Лонгслив Sale", 449000, "https://basket-15.wbcontent.net/vol2248/part224833/224833099/images/big/1.webp"));
        catalog.put("sale_hudi", new CatalogItem("Худи Sale", 499000, "https://basket-29.wbcontent.net/vol5759/part575987/575987279/images/big/1.webp"));
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                long chatId = update.getMessage().getChatId();
                String text = update.getMessage().getText();
                String user = update.getMessage().getFrom().getFirstName();

                switch (text) {
                    case "/start":
                        System.out.println("👤 @" + user + " started the bot.");
                        sendMainMenu(chatId);
                        break;

                    case "Одежда":
                        System.out.println("📂 @" + user + " opened clothes menu.");
                        sendClothesMenu(chatId);
                        break;

                    case "Лонгсливы":
                        sendVariants(chatId, "Лонгсливы", Arrays.asList("long_white", "long_black", "long_design"));
                        break;

                    case "Штаны":
                        sendVariants(chatId, "Штаны", Arrays.asList("pants_black", "pants_black"));
                        break;

                    case "Худи":
                        sendVariants(chatId, "Худи", Arrays.asList("hudi_white", "hudi_black"));
                        break;

                    case "Популярные":
                        sendVariants(chatId, "Популярные товары", Arrays.asList("popular_hudi", "popular_pants"));
                        break;

                    case "Скидки":
                        sendVariants(chatId, "Товары со скидкой 💸", Arrays.asList("sale_long", "sale_hudi"));
                        break;

                    case "Корзина":
                        System.out.println("🛒 @" + user + " viewed basket.");
                        service.sendText(chatId, orderManager.getCartSummary(chatId));
                        break;

                    case "Оплата":
                        System.out.println("💳 @" + user + " opened payment menu.");
                        sendPaymentOptions(chatId);
                        break;

                    case "🔙 Назад":
                        sendMainMenu(chatId);
                        break;

                    default:
                        service.sendText(chatId, "Выберите категорию из каталог 👇");
                        break;
                }
            }

            // кнопки для бота Акбар сделай
            if (update.hasCallbackQuery()) {
                String data = update.getCallbackQuery().getData();
                long chatId = update.getCallbackQuery().getMessage().getChatId();
                String user = update.getCallbackQuery().getFrom().getFirstName();

                if (data.startsWith("view:")) {
                    String key = data.substring(5);
                    CatalogItem item = catalog.get(key);
                    if (item != null) {
                        sendItemPhoto(chatId, key, item);
                        System.out.println("👥@" + user + " viewed " + item.getTitle());
                    }
                }
                else if (data.startsWith("add:")) {
                    String key = data.substring(4);
                    askForSize(chatId, key);
                }
                else if (data.startsWith("size:")) {
                    String[] parts = data.split(":");
                    if (parts.length == 3) {
                        String size = parts[1];
                        String key = parts[2];
                        CatalogItem item = catalog.get(key);
                        if (item != null) {
                            orderManager.addOrder(chatId, new Order(item.getTitle() + " (Размер: " + size + ")", 1, item.getPrice()));
                            service.sendText(chatId, "✅ " + item.getTitle() + " (" + size + ") добавлен в корзину!");
                            System.out.println("🛍️ @" + user + " added to basket: " + item.getTitle() + " | Size: " + size);
                        }
                    }
                }
                else if (data.equals("back_clothes")) {
                    sendClothesMenu(chatId);
                }
                else if (data.equals("pay_card")) {
                    service.sendText(chatId, """
                            💳 Оплата картой
                            Номер карты: 2281488
                            Пинкод: 5632
                            ✅ Оплатите и подтвердите заказ
                            """);
                    System.out.println("💳 @" + user + " selected card payment.");
                }
                else if (data.equals("pay_cash")) {
                    service.sendText(chatId, "💵 Вы выбрали оплату наличными при получении.");
                    System.out.println("💵 @" + user + " selected cash payment.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // меню
    private void sendMainMenu(long chatId) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId);
        msg.setText("Добро пожаловать в Bladnes 🖤\nВыберите категорию:");

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        keyboard.setResizeKeyboard(true);

        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton("Одежда"));
        row1.add(new KeyboardButton("Популярные"));

        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("Скидки"));
        row2.add(new KeyboardButton("Корзина"));

        KeyboardRow row3 = new KeyboardRow();
        row3.add(new KeyboardButton("Оплата"));
        rows.add(row1);
        rows.add(row2);
        rows.add(row3);

        keyboard.setKeyboard(rows);
        msg.setReplyMarkup(keyboard);

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendClothesMenu(long chatId) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId);
        msg.setText("Выберите тип одежды:");

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        keyboard.setResizeKeyboard(true);

        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton("Лонгсливы"));
        row1.add(new KeyboardButton("Штаны"));
        row1.add(new KeyboardButton("Худи"));
        rows.add(row1);

        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("🔙 Назад"));
        rows.add(row2);

        keyboard.setKeyboard(rows);
        msg.setReplyMarkup(keyboard);

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendVariants(long chatId, String title, List<String> keys) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId);
        msg.setText("Выберите вариант для " + title + ":");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        for (String key : keys) {
            CatalogItem item = catalog.get(key);
            if (item == null) continue;
            InlineKeyboardButton btn = new InlineKeyboardButton(item.getTitle() + " — " + (int) item.getPrice() + " сумм");
            btn.setCallbackData("view:" + key);
            rows.add(Collections.singletonList(btn));
        }

        InlineKeyboardButton back = new InlineKeyboardButton("🔙 Назад");
        back.setCallbackData("back_clothes");
        rows.add(Collections.singletonList(back));

        markup.setKeyboard(rows);
        msg.setReplyMarkup(markup);

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendItemPhoto(long chatId, String key, CatalogItem item) {
        SendPhoto photo = new SendPhoto();
        photo.setChatId(chatId);
        photo.setPhoto(new InputFile(item.getPhotoUrl()));
        photo.setCaption(item.getTitle() + "\n💰 Цена: " + (int) item.getPrice() + " сумм");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        InlineKeyboardButton add = new InlineKeyboardButton("🛒 Добавить в корзину");
        add.setCallbackData("add:" + key);
        InlineKeyboardButton back = new InlineKeyboardButton("🔙 Назад");
        back.setCallbackData("back_clothes");
        markup.setKeyboard(Arrays.asList(Arrays.asList(add, back)));

        photo.setReplyMarkup(markup);

        try {
            execute(photo);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void askForSize(long chatId, String key) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId);
        msg.setText("Выберите размер:");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        InlineKeyboardButton m = new InlineKeyboardButton("M");
        m.setCallbackData("size:M:" + key);
        InlineKeyboardButton l = new InlineKeyboardButton("L");
        l.setCallbackData("size:L:" + key);
        InlineKeyboardButton xl = new InlineKeyboardButton("XL");
        xl.setCallbackData("size:XL:" + key);

        rows.add(Arrays.asList(m, l, xl));

        InlineKeyboardButton back = new InlineKeyboardButton("🔙 Назад");
        back.setCallbackData("back_clothes");
        rows.add(Collections.singletonList(back));

        markup.setKeyboard(rows);
        msg.setReplyMarkup(markup);

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendPaymentOptions(long chatId) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId);
        msg.setText("Выберите способ оплаты:");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        InlineKeyboardButton card = new InlineKeyboardButton("💳 Картой");
        card.setCallbackData("pay_card");
        InlineKeyboardButton cash = new InlineKeyboardButton("💵 Наличными");
        cash.setCallbackData("pay_cash");

        rows.add(Arrays.asList(card, cash));
        markup.setKeyboard(rows);
        msg.setReplyMarkup(markup);

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    // для каталога
    private static class CatalogItem {
        private final String title;
        private final double price;
        private final String photoUrl;

        public CatalogItem(String title, double price, String photoUrl) {
            this.title = title;
            this.price = price;
            this.photoUrl = photoUrl;
        }

        public String getTitle() { return title; }
        public double getPrice() { return price; }
        public String getPhotoUrl() { return photoUrl; }
    }
}
