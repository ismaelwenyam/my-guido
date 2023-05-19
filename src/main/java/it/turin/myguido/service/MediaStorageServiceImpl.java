package it.turin.myguido.service;

import java.io.IOException;
import java.util.List;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CannedAccessControlList;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3Object;

import it.turin.myguido.entity.Media;
import it.turin.myguido.repository.MediaRepository;
import it.turin.myguido.utilities.Constants;

@Service
public class MediaStorageServiceImpl implements MediaStorageService{

	@Autowired MediaRepository mediaRepository;
	
	@Autowired AmazonS3 s3Client;
	
	
	@Value("${do.spaces.bucket}")
	private String doSpaceBucket;


	@Override
	public void saveMedia(MultipartFile multipartFile, String username) throws IOException {
		String extension = FilenameUtils.getExtension(multipartFile.getOriginalFilename());
		String imgName = username;
		String key = Constants.USER_PROFILE_IMAGE_FOLDER + imgName + "." + extension;
		saveImageToServer(multipartFile, key);
	}
	
	@Override
	public void saveCoordinateMedia(List<MultipartFile> files) throws IOException {
		System.out.println("START - MediaStorageServiceImpl - saveCoordinateMedia");
		files.forEach( f -> {
			String extension = FilenameUtils.getExtension(f.getOriginalFilename());
			boolean endOfExtensionFound = false;
			StringBuilder imageName = new StringBuilder(); 
			System.out.println(f.getOriginalFilename().length());
			int i = f.getOriginalFilename().length() - 1;
			while (f.getOriginalFilename().charAt(i) != '/') {
				System.out.println("I = " + i);
				System.out.println("CHAR_AT = " + f.getOriginalFilename().charAt(i));
				if(f.getOriginalFilename().charAt(i) == '.' && !endOfExtensionFound) {	
					endOfExtensionFound = true;
					i--;
					continue;
				}
				if(endOfExtensionFound) {
					imageName.append(f.getOriginalFilename().charAt(i));
					System.out.println("IMAGE_NAME = " + imageName);
				}
				i--;
			}
			System.out.println("END - imageName composition");
			StringBuilder fixedImageName = imageName.reverse();
			String key = Constants.PACKAGE_COORDINATE_MEDIA_FOLDER + fixedImageName.toString() + "." + extension;
			try {
				saveImageToServer(f, key);
			} catch (IOException e) {
				//TODO Log
				e.printStackTrace();
			}
			Media media = new Media();
			media.setFileName(imageName.toString());
			media.setFileExtention(extension);
			mediaRepository.save(media);
		});
	}
	
	private void saveImageToServer(MultipartFile multipartFile, String key) throws IOException {
		ObjectMetadata metadata = new ObjectMetadata();
		metadata.setContentLength(multipartFile.getInputStream().available());
		if (multipartFile.getContentType() != null && !"".equals(multipartFile.getContentType())) {
			metadata.setContentType(multipartFile.getContentType());
		}
		s3Client.putObject(new PutObjectRequest(doSpaceBucket, key, multipartFile.getInputStream(), metadata)
				.withCannedAcl(CannedAccessControlList.PublicRead));
	}

	@Override
	public void deleteFile(Long id) throws Exception {
		
		
	}

	@Override
	public List<Media> getImages() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public S3Object getImage(String key) throws IOException {
		S3Object fullObject = null;
		try {
			fullObject = s3Client.getObject(new GetObjectRequest(doSpaceBucket, key));
		} catch (AmazonServiceException e) {
            // The call was transmitted successfully, but Amazon S3 couldn't process 
            // it, so it returned an error response.
            e.printStackTrace();
        } catch (SdkClientException e) {
            // Amazon S3 couldn't be contacted for a response, or the client
            // couldn't parse the response from Amazon S3.
            e.printStackTrace();
        }  finally {
			if (fullObject != null) {
                fullObject.close();
            }
		}
		return fullObject;
	}

	
	
}
