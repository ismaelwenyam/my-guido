package it.turin.myguido.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.turin.myguido.entity.Country;
import it.turin.myguido.repository.CountryRepository;

@Service
public class CountryService {

	@Autowired CountryRepository countryRepository;

	public List<Country> getAllCountries() {

		return countryRepository.findAll();
	}

	public Optional<Country> getCountryByName( String countryName) {

		return countryRepository.findByCountryName(countryName);
	}


}
