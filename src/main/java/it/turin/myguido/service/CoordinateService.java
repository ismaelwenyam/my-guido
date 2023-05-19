package it.turin.myguido.service;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.transaction.Transactional;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import it.turin.myguido.entity.Coordinate;
import it.turin.myguido.entity.Media;
import it.turin.myguido.payload.request.CoordinateRequest;
import it.turin.myguido.repository.CoordinateRepository;
import it.turin.myguido.repository.MediaRepository;

@Service
public class CoordinateService {
	@Autowired CoordinateRepository coordinateRepository;
	@Autowired MediaStorageServiceImpl mediaStorageServiceImpl;
	@Autowired MediaRepository mediaRepository;

	@Transactional
	public Set<Coordinate> savePackageCoordinates (Set<CoordinateRequest> coordinatesRequest) throws IOException {		
		Set<Coordinate> coordsRequest = new HashSet<>();
		for(CoordinateRequest c : coordinatesRequest) {
			coordsRequest.add(new Coordinate(c.getLatitude(), c.getLongitude())); 
		}
		List<Coordinate> coords = coordinateRepository.saveAll(coordsRequest);
		Set<Coordinate> coordinates = new HashSet<>(coords);
		return coordinates;
	}
	
	public Set<Coordinate> saveCoordinateFromPackageUpdate (Set<Coordinate> coordinates) {
		List<Coordinate> coordx = coordinateRepository.saveAll(coordinates);
		Set<Coordinate> coords = new HashSet<>(coordx);
		return coords;
	}
}
