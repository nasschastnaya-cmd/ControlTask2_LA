package com.nastya.artgallery.repository;

import java.time.LocalDate;

import com.nastya.artgallery.model.Artist;
import com.nastya.artgallery.model.Artwork;
import com.nastya.artgallery.model.Customer;
import com.nastya.artgallery.model.Exhibition;

public class RepositoryProvider {
	private static RepositoryProvider instance = new RepositoryProvider();
	private RepositoryProvider() {}
	
	private final Repository<Artwork> artworkRepo = new ArtworkRepository();
	private final Repository<Artist> artistRepo = new ArtistRepository();
	private final Repository<Exhibition> exhibitionRepo = new ExhibitionRepository();
	private final Repository<Customer> customerRepo = new CustomerRepository();
	
	
	 public  Repository<Artwork> getArtworkRepository() { return artworkRepo; }
	 public  Repository<Artist> getArtistRepository() { return artistRepo; }
	 public  Repository<Exhibition> getExhibitionRepository() { return exhibitionRepo; }
	 public  Repository<Customer> getCustomerRepository() { return customerRepo; }
	 
	 public static RepositoryProvider getInstance() {
		 return instance;
	 }
	 public void initData() {
		    Artist artist1 = new Artist(101L, "Иван Шишкин", "Россия");
		    Artist artist2 = new Artist(102L, "Клод Моне", "Франция");
		    artistRepo.save(artist1);
		    artistRepo.save(artist2);
		    
		    artworkRepo.save(new Artwork(1L, "Утро в сосновом лесу", "Реализм", 101L, 50000.,false));
		    artworkRepo.save(new Artwork(2L, "Рожь", "Реализм", 101L, 35000.0, false));
		    artworkRepo.save(new Artwork(3L, "Водяные лилии", "Импрессионизм", 102L, 70000.0, false));

		    customerRepo.save(new Customer(1L, "Павел Третьяков", "tretyakov@mail.ru", 100000.0, "1234"));

		    Exhibition ex = new Exhibition(1L, "Классика", LocalDate.now(), LocalDate.now().plusMonths(1));
		    ex.addArtwork(1L);
		    exhibitionRepo.save(ex);

		    System.out.println("[СИСТЕМА]: База данных успешно заполнена тестовыми данными.");
	 
	}
}

