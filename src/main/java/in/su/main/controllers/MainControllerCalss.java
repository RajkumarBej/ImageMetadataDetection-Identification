package in.su.main.controllers;

import java.io.IOException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import in.su.main.entity.UserEntity;
import in.su.main.servlets.MetadataServices;
import in.su.main.templates.MongodbDataStorageTemplate;
import in.su.main.tools.CheckAiGenerated;
import in.su.main.user_service.UserDataServices;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.ai.retry.NonTransientAiException;

@Controller
@EnableWebSecurity
public class MainControllerCalss {
	
	@Autowired
	private MetadataServices services;
	
	@Autowired
	private UserDataServices userTableService;
	
	@Autowired
	private MongodbDataStorageTemplate mongodbDataStorageTemplate;
	
	@Value("classpath:/prompt/ai-prompt.st")
	private Resource sysQuery;
	
	private ChatClient groqChatClient;
	
	public MainControllerCalss(@Qualifier("openAiChatClient") ChatClient openaiChatClient) {
		this.groqChatClient=openaiChatClient;
	}
	
	@GetMapping("/ImageUploadPage")
	public String OpenImageUploadPage() {
		return "ImageMetadataExtractor";
	}
	
	@PostMapping("/imageUploaded")
	public String openMetadataExtrationResponsePage(HttpServletRequest req, Model model) {
		services.ImageMetadataExtraction(req, model);
		
		HttpSession session=req.getSession();
		
		mongodbDataStorageTemplate.storeMetadata(model.getAttribute("uploadPath").toString());
		
		session.setAttribute("uploadPath", model.getAttribute("uploadPath"));
		session.setAttribute("fileName", model.getAttribute("fileName"));
		session.setAttribute("metadata", model.getAttribute("metadata"));
		return "ImageMetadataExtractorResponsePage";
	}
	

@PostMapping("/extractMetadata")
public String openErrorPage(
        HttpServletRequest req,
        Model model) {

    try {

        services.ImageMetadataExtraction(req, model);

        HttpSession session = req.getSession();

        session.setAttribute("uploadPath",
                model.getAttribute("uploadPath"));

        session.setAttribute("fileName",
                model.getAttribute("fileName"));

        session.setAttribute("metadata",
                model.getAttribute("metadata"));

        return "ImageMetadataExtractorResponsePage";

    } catch (NonTransientAiException ex) {

        model.addAttribute("message1",
                "AI service is busy. Please try again after a few seconds.".toUpperCase());

        return "ImageMetadataExtractorResponsePage";

    } catch (Exception ex) {

        model.addAttribute("message2",
                "Something went wrong while processing your image.".toUpperCase());

        return "ImageMetadataExtractorResponsePage";
    }
}

	@GetMapping("/Find-last-loc")
	public void redirectToGoogleMap(HttpServletRequest req, HttpServletResponse res, Model model) throws IOException {
		HttpSession session=req.getSession();
		String s=(String) session.getAttribute("uploadPath");
		String s1=(String) session.getAttribute("fileName");
		
		services.findGPSCodinate(req, res, s, model);
		double latitude=(double) model.getAttribute("latitude");
		double longitude=(double) model.getAttribute("longitude");
		
		res.sendRedirect("https://www.google.com/maps?q="+latitude+","+longitude);
//		res.sendRedirect("https://www.google.com/maps?q="+"20°12'21.47\"N,85°41'46.64\"E");
	}
	@GetMapping("/Download-json")
	public String DownloadJSON(HttpServletRequest req,Model model) {
		HttpSession session=req.getSession();
		String uploadPath=(String) session.getAttribute("uploadPath");
		String fileName=(String) session.getAttribute("fileName"); 
		
		//adding session object in model boject to reflect the output in response page
		model.addAttribute("fileName",fileName);
		model.addAttribute("metadata",session.getAttribute("metadata"));
		model.addAttribute("uploadPath",uploadPath);
		
		services.generateJSON(uploadPath, fileName);
		return "ImageMetadataExtractorResponsePage";
	}
	@GetMapping("/img-test")
	public String imageTesting(HttpServletRequest req, Model model) throws Exception {
		HttpSession session=req.getSession();

		String path = (String) session.getAttribute("uploadPath");
		Resource imgResource = new FileSystemResource(path);
		CheckAiGenerated response=this.groqChatClient
				.prompt()
				.user(userSpec -> userSpec
		                .text("""
		                        Analyze the supplied image and decide whether it appears
                    AI-generated or AI-enhanced or having very very high resolution based on visual evidence. if it is than respond false.
                    Respond only with the requested JSON.
                    
                     """)
		                .media(MimeTypeUtils.IMAGE_JPEG, imgResource)
		                )
				.call()
				.entity(CheckAiGenerated.class);
		System.out.println(response);
		model.addAttribute("fileName",session.getAttribute("fileName"));
		model.addAttribute("metadata",session.getAttribute("metadata"));
		model.addAttribute("uploadPath",path);
		
		boolean isGenerated= response.generated();
		if(!isGenerated) model.addAttribute("message1","THE IMAGE IS NEITHER AI GENERATD OR ENHANCED.");
		if(isGenerated) model.addAttribute("message2","THE IMAGE IS EITHER AI GENERATED OR ENHANCED");
		return "ImageMetadataExtractorResponsePage";
	}
	
	@GetMapping("/chat")
	public ResponseEntity<String> Chat(
			@RequestParam(value="q", required = true) String query){
		String response=this.groqChatClient
				.prompt(query)
				.call()
				.content();
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/microDetailings")
	public String ProcessImageInfo(HttpServletRequest req, Model model){
		
		HttpSession session=req.getSession();
		
		String path = (String) session.getAttribute("uploadPath");
		Resource imgResource = new FileSystemResource(path);
		String response=this.groqChatClient
				.prompt()
				.user(userSpec -> userSpec
		                .text(sysQuery)
		                .media(MimeTypeUtils.IMAGE_JPEG, imgResource)
		                )
				.call()
				.content();
		
		String aiResponse = services.aiFormattedResponseGeneration(response);
		System.out.println(aiResponse);
		
		model.addAttribute("metadata",aiResponse);
		model.addAttribute("fileName",session.getAttribute("fileName"));
		model.addAttribute("uploadPath",model.getAttribute("uploadPath"));
		
		session.setAttribute("uploadPath", path);
		session.setAttribute("fileName", model.getAttribute("fileName"));
		
		return "ImageMetadataExtractorResponsePage";
	}
	
	@GetMapping("/loginPage")
	public String LoginPage() {
		return "LoginPage";
	}
	
	@GetMapping("/")
	public String Hello() {
		return "index";
	}
	
	@GetMapping("/register")
	public String showRegistrationForm(Model model) {
	    model.addAttribute("user", new UserEntity());
	    return "RegistrationPage"; // your Thymeleaf or JSP template
	}
	
	@PostMapping("/register")
	public String RegistrationPage(@ModelAttribute UserEntity user) {
		userTableService.createUser(user);
		return "LoginPage";
	}
	
	@GetMapping("/about")
	public String About(HttpServletRequest req, Model model) {
		HttpSession session = req.getSession();
		session.setAttribute("uploadPath", model.getAttribute("uploadPath"));
		session.setAttribute("fileName", model.getAttribute("fileName"));
		session.setAttribute("metadata", model.getAttribute("metadata"));
		return "about";
	}
	
	@GetMapping("/contact")
	public String Contact(HttpServletRequest req, Model model) {
		HttpSession session = req.getSession();
		session.setAttribute("uploadPath", model.getAttribute("uploadPath"));
		session.setAttribute("fileName", model.getAttribute("fileName"));
		session.setAttribute("metadata", model.getAttribute("metadata"));
		return "contact";
	}
}
