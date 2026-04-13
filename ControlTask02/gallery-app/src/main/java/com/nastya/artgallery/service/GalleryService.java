package com.nastya.artgallery.service;
import java.time.LocalDate;

import com.nastya.artgallery.dto.ActionResponse;
import com.nastya.artgallery.dto.DataResponse;
import com.nastya.artgallery.dto.ExhibitionRequest;
import com.nastya.artgallery.dto.RegisterRequest;
import com.nastya.artgallery.dto.SaleRequest;
import com.nastya.artgallery.dto.SearchRequest;
import com.nastya.artgallery.model.Artist;
import com.nastya.artgallery.model.Artwork;
import com.nastya.artgallery.model.Customer;
import com.nastya.artgallery.model.Exhibition;

public interface GalleryService {
	
	ActionResponse sellArtwork(SaleRequest request);
	ActionResponse addArtworkToExhibition(ExhibitionRequest request);
	
	ActionResponse registerArtist(RegisterRequest<Artist> request);
	ActionResponse registerArtwork(RegisterRequest<Artwork> request);
	ActionResponse registerCustomer(RegisterRequest<Customer> request);
	
	DataResponse<Artwork> getAvailableArtworks();
    DataResponse<Artwork> getArtworksByStyle(SearchRequest<String> request);
    DataResponse<Artwork> getArtworksOnExhibition(SearchRequest<Long> request);
    DataResponse<Artwork> getArtworksWithinBudget(SearchRequest<Double> request);
    DataResponse<Exhibition> getAllExhibitions();
    DataResponse<Exhibition> getExhibitionsByDate(SearchRequest<LocalDate> request);
}

	


