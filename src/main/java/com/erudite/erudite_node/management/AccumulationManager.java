package com.erudite.erudite_node.management;

import com.erudite.erudite_node.model.Environment;
import com.erudite.erudite_node.model.Knowledge;
import com.erudite.erudite_node.model.KnowledgeBase;
import com.erudite.erudite_node.service.Agent;

import java.util.*;

public class AccumulationManager {
    private static KnowledgeBase akb = new KnowledgeBase();
    public static Agent agent = new Agent();
    private static final double ACCUM_THROTTLE = 0.05;
    private static final Map<UUID, Integer> concept_approxes = new HashMap<>();

    public static void expand(UUID true_env_id) {
        var approx_env = new Environment();
        akb.addEnv(true_env_id, approx_env);
        concept_approxes.put(true_env_id, 0);
    }

    public static void accumulate(UUID env_id, List<Knowledge> knowledge) {
        List<Knowledge> approxes = new ArrayList<>();
        for (Knowledge k : knowledge) {
            approxes.add(agent.approx(k));
            if (k.getKClass() == Agent.KClasses.CONCEPT) {
                concept_approxes.put(env_id, concept_approxes.get(env_id) + 1);
            }
        }
        var approx_env = akb.getEnv(env_id);
        approx_env.addKnowledge(approxes);
        //EpsilonManager.releaseAccumulationSpace(env_id, concept_approxes.get(env_id) * ACCUM_THROTTLE);
    }

    public static KnowledgeBase getAKB(){
        return akb;
    }

    public static int getConceptualApproxes(UUID env_id) {
        return concept_approxes.get(env_id);
    }

    public static int getKTypeSize(Agent.KClasses kType){
        int kTypeSize = 0;
        for(Environment env : akb.getEnvSet().values()){
            for(Knowledge k : env.getKnowledge()){
                if(k.getKClass() == kType){
                    kTypeSize += 1;
                }
            }
        }
        return kTypeSize;
    }

    public static int getAKBSize(){
        int akbSize = 0;
        for(Environment env : akb.getEnvSet().values()){
            akbSize += env.getKnowledge().size();
        }
        return akbSize;
    }

    public static boolean approxed(UUID true_env) {
        return akb.getEnvSet().containsKey(true_env);
    }
}