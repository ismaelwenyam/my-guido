package it.turin.myguido.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.turin.myguido.entity.City;
import it.turin.myguido.entity.Country;
import it.turin.myguido.payload.response.CityResponse;
import it.turin.myguido.repository.CityRepository;

@Service
public class CityService {

@Autowired CityRepository cityRepository;
	
	
	public boolean addCity(Country country,String cityName) {
		City city = new City(cityName.toUpperCase(), country);
		if (cityRepository.save(city) instanceof City) {
			return true;
		}
		return false;
	}


	public List<CityResponse> getCities() {
		
		return cityRepository.getCities();
	}
	
	public List<CityResponse> getCitiesFromCountry(String countryName){
		return cityRepository.getCitiesFromCountry(countryName);
	}


	/*public Optional<City> getCity(String cityName) {
		return cityRepository.findByCityName(cityName);
	}*/
	
	public Optional<CityResponse> getCityByRegex (String pattern, String caseSensitivity) {
		return cityRepository.getCityResponseMapping(pattern, caseSensitivity);
	}
}
