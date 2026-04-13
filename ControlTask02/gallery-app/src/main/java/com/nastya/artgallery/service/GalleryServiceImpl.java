package com.nastya.artgallery.service;

import com.nastya.artgallery.dto.ActionResponse;
import com.nastya.artgallery.dto.DataResponse;
import com.nastya.artgallery.dto.ExhibitionRequest;
import com.nastya.artgallery.dto.RegisterRequest;
import com.nastya.artgallery.dto.SaleRequest;
import com.nastya.artgallery.dto.SearchRequest;
import com.nastya.artgallery.model.*;
import com.nastya.artgallery.repository.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class GalleryServiceImpl implements GalleryService {
	private final RepositoryProvider provider = RepositoryProvider.getInstance();

	private final Repository<Artwork> artworkRepo = provider.getArtworkRepository();
	private final Repository<Artist> artistRepo = provider.getArtistRepository();
	private final Repository<Exhibition> exhibitionRepo = provider.getExhibitionRepository();
	private final Repository<Customer> customerRepo = provider.getCustomerRepository();

	@Override
	public ActionResponse sellArtwork(SaleRequest request) {
		try {
			Long artworkId = request.getArtworkId();
			Long customerId = request.getCustomerId();

			Artwork artwork = artworkRepo.findById(artworkId)
					.orElseThrow(() -> new RepositoryException("Painting with Id:" + artworkId + "is Not Found"));
			Customer customer = customerRepo.findById(customerId)
					.orElseThrow(() -> new RepositoryException("Customer with Id:" + customerId + "is Not Found"));

			if (artwork.isSold()) {
				throw new ServiceException("Impossoble to sell. The painting has already been sold");
			}
			if (customer.getBudget() < artwork.getPrice()) {
				throw new ServiceException(
						"Insufficient funds.Price:" + artwork.getPrice() + "Budget:" + customer.getBudget());
			}
			 if (!customer.getPassword().equals(request.getPassword())) {
		            throw new ServiceException("Incorrect password for this ID!");
		        }
			artwork.setSold(true);
			customer.addPurchase(artworkId, artwork.getPrice());

			return new ActionResponse(true,
					"The deal has been successfully completed! Buyer: " + customer.getFullname());

		} catch (RepositoryException | ServiceException e) {

			return new ActionResponse(false, e.getMessage());
		}
	}

	@Override
	public ActionResponse addArtworkToExhibition(ExhibitionRequest request) {
		try {
			Long artworkId = request.getArtworkId();
			Long exhibitionId = request.getExhibitionId();

			Artwork artwork = artworkRepo.findById(artworkId)
					.orElseThrow(() -> new RepositoryException("Painting with Id:" + artworkId + "is Not Found"));
			Exhibition exhibition = exhibitionRepo.findById(exhibitionId)
					.orElseThrow(() -> new RepositoryException("Exhibition is not found"));
		if (artwork.isSold()) {
				throw new ServiceException("The painting has already been sold");
			}
		List<Exhibition> allExhibition = exhibitionRepo.findAll();
			for (Exhibition existingEx : allExhibition) {
				if (existingEx.getArtworkIds().contains(artworkId)) {
					if (isDatesOverlap(exhibition, existingEx)) {
						throw new ServiceException(
								"Date conflict. The painting is already on display." + existingEx.getTitle() + "("
										+ existingEx.getStartDate() + "-" + existingEx.getEndDate() + ");");
					}
				}
			}
		exhibition.addArtwork(artworkId);

			return new ActionResponse(true, "The painting'" + artwork.getTitle()
					+ " successfully added to the exhibition " + exhibition.getTitle() + "'");

		} catch (RepositoryException | ServiceException e) {
			return new ActionResponse(false, e.getMessage());
		}
	}

	private boolean isDatesOverlap(Exhibition e1, Exhibition e2) {
		return !e1.getStartDate().isAfter(e2.getEndDate()) && !e1.getEndDate().isBefore(e2.getStartDate());
	}

	@Override
	public DataResponse<Artwork> getArtworksWithinBudget(SearchRequest<Double> request) {
		try {
			double maxPrice = request.getCriteria();
			List<Artwork> foundArtworks = artworkRepo.findAll().stream().filter(a -> a.isSold())
					.filter(a -> a.getPrice() <= maxPrice).toList();
			if (foundArtworks.isEmpty()) {
				return new DataResponse<>(foundArtworks,
						"Unfortunately, no paintings were found for the specified price.");
			}
			return new DataResponse<>(foundArtworks, "Paintings found: " + foundArtworks.size());

		} catch (Exception e) {

			return new DataResponse<>(List.of(), "Search error:: " + e.getMessage());
		}
	}

	public DataResponse<Artwork> getArtworksByStyle(SearchRequest<String> request) {
		try {
			String styleCriteria = request.getCriteria().trim();

			List<Artwork> found = artworkRepo.findAll().stream().filter(a -> a.isSold())
					.filter(a -> a.getStyle().equalsIgnoreCase(styleCriteria)).toList();
			if (found.isEmpty()) {
				return new DataResponse<>(found, "Paintings style" + styleCriteria + "is not found.");
			}
			return new DataResponse<>(found, "Paintings found in the style " + styleCriteria + ": " + found.size());
		} catch (Exception e) {
			return new DataResponse<>(List.of(), "Ошибка при поиске по стилю: " + e.getMessage());
		}
	}

	@Override
	public DataResponse<Artwork> getAvailableArtworks() {
		try {
			List<Artwork> available = artworkRepo.findAll().stream().filter(a -> !a.isSold()).toList();
			if (available.isEmpty()) {
				return new DataResponse<>(available, "At the moment all paintings are sold or missing.");
			}
			return new DataResponse<>(available, "Paintings available for purchase: " + available.size());

		} catch (Exception e) {
			return new DataResponse<>(List.of(), "Error getting list: " + e.getMessage());
		}
	}

	public DataResponse<Artwork> getArtworksOnExhibition(SearchRequest<Long> request) {
		try {
			Long exhibitionId = request.getCriteria();
			Exhibition exhibition = exhibitionRepo.findById(exhibitionId)
					.orElseThrow(() -> new RepositoryException("Exhibition with Id " + exhibitionId + " is not found"));
			List<Artwork> artworks = exhibition.getArtworkIds().stream().map(id -> artworkRepo.findById(id))
					.filter(Optional::isPresent).map(Optional::get).toList();

			if (artworks.isEmpty()) {
				return new DataResponse<>(artworks,
						"At the exhibition '" + exhibition.getTitle() + "' no paintings yet.");
			}

			return new DataResponse<>(artworks, "List of paintings in the exhibition '" + exhibition.getTitle() + "':");

		} catch (RepositoryException e) {

			return new DataResponse<>(List.of(), e.getMessage());
		} catch (Exception e) {

			return new DataResponse<>(List.of(), "An error occurred: " + e.getMessage());
		}
	}

	@Override
	public ActionResponse registerArtist(RegisterRequest<Artist> request) {
		try {
			Artist artist = request.getEntity();
			artistRepo.save(artist);
			return new ActionResponse(true, "Artist'" + artist.getName() + "' successfully registered.");
		} catch (Exception e) {
			return new ActionResponse(false, "Artist registration error: " + e.getMessage());
		}
	}

	@Override
	public ActionResponse registerArtwork(RegisterRequest<Artwork> request) {
		try {
			Artwork artwork = request.getEntity();
			artworkRepo.save(artwork);
			return new ActionResponse(true, "Painting '" + artwork.getTitle() + "' added to the catalog.");
		} catch (Exception e) {
			return new ActionResponse(false, "Painting registration error: " + e.getMessage());
		}
	}

	@Override
	public ActionResponse registerCustomer(RegisterRequest<Customer> request) {
		try {
			Customer customer = request.getEntity();
			customerRepo.save(customer);
			return new ActionResponse(true, "Customer '" + customer.getFullname() + "' successfully added.");
		} catch (Exception e) {
			return new ActionResponse(false, "Customer registration error: " + e.getMessage());
		}
		}
	@Override
	public DataResponse<Exhibition> getAllExhibitions() {
	    List<Exhibition> exhibitions = exhibitionRepo.findAll();
	    return new DataResponse<>(exhibitions, "All exhibition list");
	}

	@Override
	public DataResponse<Exhibition> getExhibitionsByDate(SearchRequest<LocalDate> request) {
	    LocalDate date = request.getCriteria();
	    List<Exhibition> found = exhibitionRepo.findAll().stream()
	            .filter(ex -> !date.isBefore(ex.getStartDate()) && !date.isAfter(ex.getEndDate()))
	            .toList();
	            
	    if (found.isEmpty()) {
	        return new DataResponse<>(found, "On date " + date + " no exhibitions are planned.");
	    }
	    return new DataResponse<>(found, "Exhibitions taking place " + date + ":");
	}
}
