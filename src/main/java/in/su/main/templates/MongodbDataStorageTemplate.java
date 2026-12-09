package in.su.main.templates;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class MongodbDataStorageTemplate {
	private MongoTemplate mongoTemplate;
	
	public MongodbDataStorageTemplate(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}
	
	public void storeMetadata(String uploadPath) {
		File imageFile = new File(uploadPath);
		Metadata metadata;
		String jsonString = "";
		Map<String, Object> metadataMap = new HashMap<>();
		try {
			metadata = ImageMetadataReader.readMetadata(imageFile);
			
			for (Directory directory : metadata.getDirectories()) {
				Map<String, String> directoryMap = new HashMap<>();
				
				for (Tag tag : directory.getTags()) {
					directoryMap.put(tag.getTagName(), tag.getDescription());
				}
				
				metadataMap.put(directory.getName(), directoryMap);
			}
			// Convert to JSON
			ObjectMapper objectMapper = new ObjectMapper();
			jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(metadataMap);
		}catch (Exception e) {
			e.printStackTrace();
		}
			
		//store the json formatted metadata in mongodb if it is not exist previously.
		Document document = Document.parse(jsonString);
		String imageName = document.getString("imageName");

	    Query query = new Query(
	        Criteria.where("imageName").is(imageName)
	    );

	    Document existingDocument = mongoTemplate.findOne(
	        query,
	        Document.class,
	        "JSON_Formatted_Image_Metadata"
	    );

	    if (existingDocument == null) {
	    	mongoTemplate.insert(document, "JSON_Formatted_Image_Metadata");
	    }
		//System.out.println(savedDocument);
	}
}
