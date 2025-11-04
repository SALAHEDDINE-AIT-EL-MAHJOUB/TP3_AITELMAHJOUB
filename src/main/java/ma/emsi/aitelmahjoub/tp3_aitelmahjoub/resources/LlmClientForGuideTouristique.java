package ma.emsi.aitelmahjoub.tp3_aitelmahjoub.resources;


import com.google.gson.Gson;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

public class LlmClientForGuideTouristique {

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
        
        return gson.toJson(infos);
    }

    public String obtenirInfos(String lieu, int count) throws Exception {
         String prompt = "Donne-moi exactement " + count + " endroits à visiter pour \"" + lieu + "\" " +
                "avec un court titre et une description en JSON. Exemple de sortie attendue : " +
                "{\"ville_ou_pays\":\"" + lieu + "\", \"endroits_a_visiter\":[\"...\",\"...\"], \"prix_moyen_repas\":\"...\"}";

      
        String json = obtenirInfos(lieu);
        InfosTouristiques infos = gson.fromJson(json, InfosTouristiques.class);

        if (infos == null) {
            throw new Exception("Impossible de parser la réponse du LLM pour: " + lieu);
        }

        int limit = Math.max(1, count); 
        if (infos.endroits_a_visiter().size() > limit) {
            InfosTouristiques infosLimitees = new InfosTouristiques(
                infos.ville_ou_pays(),
                infos.endroits_a_visiter().subList(0, Math.min(limit, infos.endroits_a_visiter().size())),
                infos.prix_moyen_repas()
            );
            return gson.toJson(infosLimitees);
        }

        return json;
    }


}