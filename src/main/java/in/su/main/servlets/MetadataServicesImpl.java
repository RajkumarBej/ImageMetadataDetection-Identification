package in.su.main.servlets;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@Service
public class MetadataServicesImpl implements MetadataServices {
	
	private static final Parser PARSER =
            Parser.builder().build();

    private static final HtmlRenderer RENDERER =
            HtmlRenderer.builder()
                    .escapeHtml(true)
                    .sanitizeUrls(true)
                    .build();
	
	@Override
	public void ImageMetadataExtraction(HttpServletRequest req, Model model) {
		Part uploadedFile;
		try {
			uploadedFile = req.getPart("file");
			String original = uploadedFile.getSubmittedFileName();

			if (original == null || original.isBlank()) {
            model.addAttribute("error", "Please choose an image file.");
            return;
        	}

			String safeName = Paths.get(original).getFileName().toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        	Path dir = Paths.get(System.getProperty("java.io.tmpdir"), "uploads");
        	Files.createDirectories(dir);
        	Path target = dir.resolve(System.currentTimeMillis() + "_" + safeName);

			try (InputStream in = uploadedFile.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        	String uploadPath = target.toString();
			//calling the function
			String metadata= metadataToStrngConversion(uploadPath);
			
			//storing the metadata to model
			model.addAttribute("metadata",metadata);
			model.addAttribute("fileName",original);	
			model.addAttribute("uploadPath",uploadPath);
		} catch (Exception e) {
			System.out.println(e);
		}
	}
	

 String metadataToStrngConversion(String uploadPath)throws ImageProcessingException, IOException{
		StringBuilder sb=new StringBuilder();
		
		File imageFile = new File(uploadPath);
		Metadata metadata = ImageMetadataReader.readMetadata(imageFile);

		for (Directory directory : metadata.getDirectories()) {
			//Map<String, String> directoryMap = new HashMap<>();
			sb.append("<br><br><B><U>"+directory.getName()).append("</U></B><br>");
			
			for (Tag tag : directory.getTags()) {
				//directoryMap.put(tag.getTagName(), tag.getDescription());
				//out.println(tag.getTagName()+" = "+tag.getDescription());
				sb.append(tag.getTagName()).append(" = ").append(tag.getDescription()).append("<br>");
			}
			//metadataMap.put(directory.getName(), directoryMap);
			//out.println(directory.getName());
			//sb.append(directory.getName()).append("<br>");
		}
		
		return sb.toString();
	}
	
	@Override
	public void findGPSCodinate(HttpServletRequest req, HttpServletResponse res, String uploadPath, Model model)  {
		Map<String, String> codinates=new HashMap<>();
		File imageFile = new File(uploadPath);
		Metadata metadata;
		try {
			metadata = ImageMetadataReader.readMetadata(imageFile);
			for (Directory directory : metadata.getDirectories()) {
				for (Tag tag : directory.getTags()) {
					String tagName = tag.getTagName();
					//System.out.println(tagName);
					if (tagName.equalsIgnoreCase("GPS Latitude") ||
							tagName.equalsIgnoreCase("GPS Longitude") ||
							tagName.equalsIgnoreCase("GPS Latitude Ref") ||
							tagName.equalsIgnoreCase("GPS Longitude Ref")) {
						
						codinates.put(tagName, tag.getDescription());
						//System.out.println(tagName+"***** "+tag.getDescription());
					}
				}
			}
			
		} catch (ImageProcessingException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//System.out.println(codinates);
		
		//remove space from the codinates
//		String latitude=removeSpaceFromGPSCodinates(codinates.get("GPS Latitude"))+codinates.get("GPS Latitude Ref");
//		String longitude=removeSpaceFromGPSCodinates(codinates.get("GPS Longitude"))+codinates.get("GPS Longitude Ref");
//		System.out.println(latitude+"  &  "+longitude);
		
		double dmslatitude=parseDms(codinates.get("GPS Latitude")+codinates.get("GPS Latitude Ref"));
		double dmslongitude=parseDms(codinates.get("GPS Longitude")+codinates.get("GPS Longitude Ref"));
		
		model.addAttribute("latitude",dmslatitude);
		model.addAttribute("longitude",dmslongitude);
		
//		System.out.println(dmslatitude+"  &  "+dmslongitude);
	}
	
	public String removeSpaceFromGPSCodinates(String str) {
		String correctStr="";
		int i=0;
		while(i<str.length()) {
			if(str.charAt(i)!=' ')
				correctStr=correctStr+str.charAt(i);
			i++;
		}
		return correctStr;
	}
	
	//converting the string codinates into DMS double value
    public double parseDms(String dms) {
        // Example input: "20°12'21.47\"N" or "85°41'46.64\"E"
        dms = dms.trim();

        // Extract hemisphere (last character)
        char hemisphere = dms.charAt(dms.length() - 1);

        // Remove hemisphere letter
        String value = dms.substring(0, dms.length() - 1);

        // Replace symbols with spaces for splitting
        value = value.replace("°", " ")
                     .replace("'", " ")
                     .replace("\"", " ")
                     .trim();

        String[] parts = value.split("\\s+");
        double degrees = Double.parseDouble(parts[0]);
        double minutes = Double.parseDouble(parts[1]);
        double seconds = Double.parseDouble(parts[2]);

        double decimal = degrees + (minutes / 60.0) + (seconds / 3600.0);

        // Apply sign based on hemisphere
        if (hemisphere == 'S' || hemisphere == 'W') {
            decimal = -decimal;
        }

        return decimal;
    }
	
	@Override
	public void generateJSON(String uploadPath,String fileName) {
		File imageFile = new File(uploadPath);
		Metadata metadata;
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
			String jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(metadataMap);
			// Save JSON to file
			FileWriter fileWriter = new FileWriter("C://Users//surya//eclipse-workspace//SpringBootS3U//src//main//resources//static//Documents//"+fileName+".json");
			fileWriter.write(jsonString);
			fileWriter.close();
		} catch (ImageProcessingException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	
//---------------------------for multipart file generation----------------------------------------------------------
	public MultipartFile convertToMultipartFile(String path) throws Exception {
		File file = new File(path);
        // Detect MIME type automatically
        String contentType = Files.probeContentType(file.toPath());

        // Fallback if detection fails
        if (contentType == null) {
            contentType = getMimeTypeFromExtension(file.getName());
        }

        return new MockMultipartFile(
                file.getName(),
                file.getName(),
                contentType,
                new FileInputStream(file)
        );
    }

    // Fallback method
    private String getMimeTypeFromExtension(String fileName) {
        String lower = fileName.toLowerCase();

        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";

        return "application/octet-stream";
    }
   //-------------------------------------------------------------------------------------------------------------------------
   //-------------------------------------------------------------------------------------------------------------------------

	@Override
	public String aiFormattedResponseGeneration(String aiResponse) {
		if (aiResponse == null || aiResponse.isBlank()) {
            return "";
        }
        return RENDERER.render(PARSER.parse(aiResponse));
	}

}
