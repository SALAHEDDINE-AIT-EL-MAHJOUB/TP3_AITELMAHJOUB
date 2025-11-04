package ma.emsi.aitelmahjoub.tp3_aitelmahjoub.resources;


import com.google.gson.Gson;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

public class    LlmClientForGuideTouristique {

    private GuideTouristique guideTouristique;

    private Gson gson;

    public LlmClientForGuideTouristique() {
        String apiKey = System.getenv("GEMINI_KEY");

        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-2.0-flash-exp")
                .build();

        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);

        this.guideTouristique = AiServices.builder(GuideTouristique.class)
                .chatModel(model)
                .chatMemory(chatMemory)
                .build();
        this.gson = new Gson();
    }

    public String obtenirInfos(String villeOuPays) {
        InfosTouristiques infos = guideTouristique.obtenirInfosTouristiques(villeOuPays);
        
        // Validation stricte: limiter à exactement 2 endroits
        if (infos.endroits_a_visiter().size() > 2) {
            // Créer une nouvelle instance avec seulement les 2 premiers endroits
            InfosTouristiques infosLimitees = new InfosTouristiques(
                infos.ville_ou_pays(),
                infos.endroits_a_visiter().subList(0, 2), // Prendre seulement les 2 premiers
                infos.prix_moyen_repas()
            );
            return gson.toJson(infosLimitees);
        }
        
        return gson.toJson(infos);
    }
}