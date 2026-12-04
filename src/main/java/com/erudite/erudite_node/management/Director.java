package com.erudite.erudite_node.management;

import com.erudite.erudite_node.EruditeApplication;
import com.erudite.erudite_node.model.*;
import com.erudite.erudite_node.service.Agent;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.type.*;
import okhttp3.*;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * The Director is responsible for determining the "needs" of this node based on currently accumulated knowledge,
 * used & available memory/resources, etc, and orchestrating the appropriate actions as such. Primarily, it determines the
 * pacing and order of training & interaction, as well as throttling training and interaction commands through an algorithm
 * similar to the epsilon-greedy policy. It is also the only class that can send outgoing endpoint requests to external
 * entities such as the Interface and other nodes.
 * TODO: Revise explanation of what the Director does
 */
public class Director {
    private static double expansion_prob = 1.0;
    private static double lottery_prob = 1.0;
    private static final double PES_DELTA = 0.005;
    private static final double EXPANSION_THROTTLE = 0.05;
    private static final double EXPANSION_SIZE = 5;
    private static UUID next_true_env;
    private static Map<UUID, Integer> tkb_env_indices = new HashMap<>();
    private static int pulled_tk = 0;
    private static int tkbSize = 0;
    private static List<UUID> consumed_envs = new ArrayList<>();

    public static KnowledgeBase tkb = new KnowledgeBase();

    public static void init() {
        InterfaceSimulator.initTKB(tkb);
        tkbSize = tkb.getSize();
        for (Environment env: tkb.getEnvSet().values()) {
            if (env != null) {
                System.out.println("not null");
                System.out.println("size: " + env.getKnowledge().size());
            }
        }
    }

    public static Knowledge request(UUID env_id){
        Knowledge k = tkb.getEnv(env_id).getKnowledge().get(tkb_env_indices.get(env_id));
        tkb_env_indices.put(env_id, tkb_env_indices.get(env_id) + 1);
        pulled_tk += 1;
        return k;
    }

    public static List<Knowledge> getTrueKnowledge(UUID env_id) {
        ArrayList<Knowledge> trueKnowledge = new ArrayList<>();
        for (int i = 0; i < EXPANSION_SIZE; i++) {
            tkb_env_indices.put(env_id, tkb_env_indices.get(env_id) + 1);
            trueKnowledge.add(tkb.getEnv(env_id).getKnowledge().get(tkb_env_indices.get(env_id)));
        }
        return trueKnowledge;
    }

    /*
    Progressive Epsilon System
     */
    public static void pes() {
        System.out.println("starting PES");
        double s = Math.random();
        System.out.println("lottery prob: " + lottery_prob);
        if (s <= lottery_prob) {
            System.out.println("lottery");
            EpsilonManager.lotteryConstant();
            //EpsilonManager.lotteryRand();
        } else {
            System.out.println("welfare");
            EpsilonManager.welfare();
        }
        lottery_prob -= PES_DELTA;
    }

    public static boolean isConsumed(UUID env_id) {
        return consumed_envs.contains(env_id);
    }

    public static int direct() {
        System.out.println("Pulled TK: " + pulled_tk);
        System.out.println("TKB Size: " + tkbSize);
        if (pulled_tk == tkbSize) {
            return -1;
        }

        for (UUID uuid : tkb.getEnvSet().keySet()) {
            if (tkb_env_indices.get(uuid) != null) {
                if (tkb_env_indices.get(uuid) == (tkb.getEnv(uuid).getKnowledge().size())) {
                    System.out.println("env consumed, env index: " + tkb_env_indices.get(uuid));
                    System.out.println("env size: " + tkb.getEnv(uuid).getKnowledge().size());
                    tkb_env_indices.remove(uuid);
                    consumed_envs.add(uuid);
                }
            }
        }

        // Master epsilon
        double s = Math.random();
        if (s <= expansion_prob) { // Expansion
            System.out.println("expanding");
            UUID true_env_id = null;
            for (UUID uuid : tkb.getEnvSet().keySet()) {
                if (!AccumulationManager.approxed(uuid) && !consumed_envs.contains(uuid)) {
                    true_env_id = uuid;
                    break;
                }
            }
            if (true_env_id == null) {
                System.out.println("cannot find unused true env");
                expansion_prob = 0;
                return 0;
            }
            tkb_env_indices.put(true_env_id, 0);
            EpsilonManager.expansion(true_env_id);
            EpsilonManager.epsilon(true_env_id);
            System.out.println("done with expansion");
        }
        else {
            //pas();
            pes();
        }
        expansion_prob -= EXPANSION_THROTTLE;
        return 0;
    }

/*
FORMAL ARCHITECTURE FOR DIRECTOR:
EPSILON MANAGER: Orchestrates and regulates pacing/order of accumulation vs interaction FOR ALL ENVIRONMENTS of a TKB
    Description: Orchestrates accumulation or interaction processes nondeterministically, monitors size of AKB & used memory/resources to manage processes' relative execution probabilities and orchestrates
    other appropriate knowledge/memory management actions
ACCUMULATION MANAGER: Orchestrates and regulates accumulation processes to meet AKB requirements it defines, tracks information about the AKB (manages it for all environments)
    Description: Creates and kicks off an accumulation process and acts as an interface for all AKB information. In director context, tracks and balances the relative approx percentage distribution across all
    k types and communicates with Epsilon Manager to find respective Epsilon process managing its accumulation process and get sufficient accumulation space for balancing distributions & meeting any other defined
    AKB requirements
INTERACTION MANAGER: Orchestrates and regulates interaction processes to meet interaction requirements it defines, tracks information about all environment interactions
    Description: Creates and kicks off an interaction process and acts as an interface for all interaction information. Communicates with Epsilon Manager to find respective Epsilon process managing its interaction
    process and get sufficient accumulation space for meeting any defined interaction requirements


    Epsilon-greedy policy for training vs interaction:
1. e = training probability
2. e_i = 100%
3. Use AKB size to throttle training prob (e = -mx, where x = AKB size)
May need to do this for each env according to each env's AKB size
4. Converse of e = interaction probability

(This occurs per environment)
Sample to decide training vs interaction
If training: hit env interface endpoint for instance, algo, etc.
How to orchestrate diff knowledge type approximations (during training)? // (what order should they be approxed in)?
One option: approx according to rel approx percentage of each k type in AKB
Rel approx % = # of k type approximations in AKB / # of total approximations in AKB (AKB size)
"Balance" distribution of k type approximations so it reaches standard spec
While training, need an algorithm that automatically adjusts the k type to be approxed to keep k type approx distribution balanced
Will pick random k type initially & when distributions are balanced adequately
Because this algorithm would work within the epsilon-greedy policy for training vs interaction, the algorithm may not consistently enforce specific reqs for each k type.
To handle this, rel approx requirements must be estimated ranges for each k type - must check during epsilon-greedy if ranges have been exceeded/unfulfilled and if so, increase training prob appropriately to provide more opportunities to handle it
Interactions MAY create new approximations - need to develop example cases where this could happen, but supporting this will involve either allowing interactive processes to increase training prob, or allowing them to directly create approx, letting epsilon-greedy manage any changes necessary to maintain distribution

*/

}
