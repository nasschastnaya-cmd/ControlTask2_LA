package com.nastya.artgallery.controller;

import com.nastya.artgallery.dto.*;
import com.nastya.artgallery.model.Artist;
import com.nastya.artgallery.model.Artwork;
import com.nastya.artgallery.model.Customer;
import com.nastya.artgallery.service.GalleryService;
import com.nastya.artgallery.service.ServiceProvider;

import java.time.LocalDate;
import java.util.Scanner;

public class ConsoleController {

	private final GalleryService service = ServiceProvider.getIntance().getGalleryService();
	private final Scanner scanner = new Scanner(System.in);

	public void start() {
		while (true) {
			System.out.println("\n===== ГЛАВНОЕ МЕНЮ ГАЛЕРЕИ =====");
			System.out.println("1. Посмотреть каталог картин");
			System.out.println("2. Поиск картины (стиль/бюджет)");
			System.out.println("3. Купить картину");
			System.out.println("4. Выставки");
			System.out.println("5. Зарегестрироваться");
			System.out.println("0. Выход");
			System.out.print("Выберите действие: ");

			String choice = scanner.nextLine();
			switch (choice) {
			case "1" -> showAvailable();
			case "2" -> searchMenu();
			case "3" -> processSale();
			case "4" -> exhibitionsMenu();
			case "5" -> registrationMenu();
			case "0" -> {
				return;
			}
			default -> {
				System.out.println("Ошибка: попробуйте снова.");
			}
			}
		}
	}

	private void showAvailable() {
		System.out.println("\n--- КАТАЛОГ КАРТИН В НАЛИЧИИ ---");
		printDataResponse(service.getAvailableArtworks());
	}

	private void searchMenu() {
		System.out.println("\n. Поиск по стилю");
		System.out.println("2. Поиск по бюджету");
		String subChoice = scanner.nextLine();
		if (subChoice.equals("1")) {
			System.out.println("Введите стиль: ");
			printDataResponse(service.getArtworksByStyle(new SearchRequest<>(scanner.nextLine())));
		} else if (subChoice.equals("2")) {
			System.out.println("Максимальная цена: ");
			double budget = Double.parseDouble(scanner.nextLine());
			printDataResponse(service.getArtworksWithinBudget(new SearchRequest<>(budget)));
		}
	}

	private void processSale() {
		showAvailable();
	    System.out.print("ID картины: ");
	    Long artId = Long.parseLong(scanner.nextLine());
	    System.out.print("Ваш ID покупателя: ");
	    Long custId = Long.parseLong(scanner.nextLine());
	    System.out.print("Введите пароль: "); 
	    String password = scanner.nextLine();

	    SaleRequest request = new SaleRequest(artId, custId, password);
	    printActionResponse(service.sellArtwork(request));
	}
	private void exhibitionsMenu() {
		System.out.println("\n--- РАБОТА С ВЫСТАВКАМИ ---");
		System.out.println("1. Показать все выставки");
		System.out.println("2. Найти выставки по дате");
		System.out.println("3. Посмотреть картины на выставке (по ID)");

		String choice = scanner.nextLine();
		switch (choice) {
		case "1" -> printDataResponse(service.getAllExhibitions());
		case "2" -> {
			System.out.print("Введите дату (ГГГГ-ММ-ДД): ");
			try {
				LocalDate date = LocalDate.parse(scanner.nextLine());
				printDataResponse(service.getExhibitionsByDate(new SearchRequest<>(date)));
			} catch (Exception e) {
				System.out.println("Ошибка формата даты. Пример: 2023-10-15");
			}
		}
		case "3" -> {
			System.out.print("Введите ID выставки: ");
			try {
				Long exId = Long.parseLong(scanner.nextLine());
				printDataResponse(service.getArtworksOnExhibition(new SearchRequest<>(exId)));
			} catch (Exception e) {
				System.out.println("Некорректный ID.");
			}
		}
		}
	}

	private void registerCustomer() {
		System.out.println("\n--- Регистрация нового клиента ---");
		System.out.print("Введите ваше имя: ");
		String name = scanner.nextLine();
		System.out.print("Введите ваш email: ");
		String email = scanner.nextLine();
		System.out.print("Введите ваш стартовый бюджет: ");
		double budget = Double.parseDouble(scanner.nextLine());
		System.out.print("Введите пароль: ");
		String password = scanner.nextLine();

		Long id = System.currentTimeMillis() % 1000;
		Customer customer = new Customer(id, name, email, budget, password);

		printActionResponse(service.registerCustomer(new RegisterRequest<>(customer)));
		System.out.println("Запомните ваш ID для покупок: " + id);
	}

	private void registerArtist() {
		System.out.println("\n--- Регистрация художника ---");
		System.out.print("Введите ваше имя: ");
		String name = scanner.nextLine();
		System.out.print("Ваша страна: ");
		String country = scanner.nextLine();
		
		Long id = (System.currentTimeMillis() % 1000) + 100;
		Artist artist = new Artist(id, name, country);

		printActionResponse(service.registerArtist(new RegisterRequest<>(artist)));
		System.out.println("Ваш ID художника: " + id);
	}
	private void registerArtwork() {
	    System.out.println("\n--- Добавление новой картины ---");
	    System.out.print("Введите название картины: ");
	    String title = scanner.nextLine();
	    System.out.print("Введите стиль (например, Реализм): ");
	    String style = scanner.nextLine();
	    System.out.print("Введите вашу цену: ");
	    double price = Double.parseDouble(scanner.nextLine());
	    System.out.print("Введите ваш ID художника: ");
	    Long artistId = Long.parseLong(scanner.nextLine());

	    Long id = System.currentTimeMillis() % 1000; 
	    Artwork artwork = new Artwork(id, title, style, artistId, price, false);
	    
	    printActionResponse(service.registerArtwork(new RegisterRequest<>(artwork)));
	    System.out.println("Картина добавлена! ID картины: " + id);
	}

	private void registrationMenu() {
	    System.out.println("\n--- ОКНО РЕГИСТРАЦИИ ---");
	    System.out.println("1. Зарегистрироваться как Клиент");
	    System.out.println("2. Зарегистрироваться как Художник");
	    System.out.println("3. Добавить новую картину (для художников)");
	    System.out.println("0. Назад");
	    
	    String choice = scanner.nextLine();
	    switch (choice) {
	        case "1" -> registerCustomer();
	        case "2" -> registerArtist();
	        case "3" -> registerArtwork();
	        case "0" -> { return; }
	    default -> System.out.println("Неверный выбор.");
		}
	}

	private <T> void printDataResponse(DataResponse<T> response) {
		System.out.println("\n[СИСТЕМА]: " + response.getMessage());
		if (response.getData().isEmpty()) {
			System.out.println("   (пусто)");
		} else {
			response.getData().forEach(item -> System.out.println(" • " + item));
		}
	}

	private void printActionResponse(ActionResponse response) {
		if (response.isSuccess()) {
			System.out.println("✅ УСПЕХ: " + response.getMessage());
		} else {
			System.out.println("❌ ОТКАЗ: " + response.getMessage());
		}
	}
}
