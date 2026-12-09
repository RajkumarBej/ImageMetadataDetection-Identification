package in.su.main.servlets;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;

public class FindGPSCodinate {
	public void findGPSCodinate(String uploadPath) throws ImageProcessingException, IOException {
		Map<String, String> codinates=new HashMap<>();
		
		File imageFile = new File(uploadPath);
		Metadata metadata = ImageMetadataReader.readMetadata(imageFile);
		
        for (Directory directory : metadata.getDirectories()) {
            for (Tag tag : directory.getTags()) {
                String tagName = tag.getTagName();
                if (tagName.equalsIgnoreCase("GPS Latitude Ref") ||
                    tagName.equalsIgnoreCase("GPS Latitude") ||
                    tagName.equalsIgnoreCase("GPS Longitude Ref") ||
                    tagName.equalsIgnoreCase("GPS Longitude")) {
                	
                	codinates.put(tagName, tag.getDescription());
                }
            }
        }
	}
}
