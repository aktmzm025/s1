package com.milite.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.milite.dto.*;
import com.milite.service.BattleService;
import com.milite.service.SkillService;
import com.milite.battle.BattleSession;
import com.milite.battle.BattleMonsterUnit;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
@RequestMapping("/battle")
@RestController
public class BattleController {

    @Setter(onMethod_ = @Autowired)
    private BattleService service;

    @Setter(onMethod_ = @Autowired)
    private SkillService skillservice;

    // BattleSession 저장소 (예시 구현)
    private static final Map<String, BattleSession> SessionMemory = new HashMap<>();

    @PostMapping("/start")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> startBattle(@RequestParam("PlayerID") String PlayerID) {
        System.out.println("=== 전투 시작 단계 - Player : " + PlayerID + " ===");
        try {
            BattleResultDto initResult = service.battle(PlayerID);
            Map<String, Object> battleStatus = service.getBattleStatus(PlayerID);

            // Map.of 대신 HashMap 사용 (null-safe)
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("stage", "battleReady");
            responseMap.put("message", "전투가 시작되었습니다. 스킬을 선택해주세요");
            responseMap.put("initResult", initResult);
            responseMap.put("battleStatus", battleStatus);
            responseMap.put("needsPlayerInput", battleStatus.get("needsPlayerInput"));
            responseMap.put("currentUnit", battleStatus.get("currentUnit"));
            responseMap.put("playerHp", battleStatus.get("playerHp"));
            responseMap.put("aliveMonsters", battleStatus.get("aliveMonsters"));
            
            return ResponseEntity.ok(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            // 에러 응답도 HashMap 사용
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("error", "전투 시작 중 오류 발생: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @PostMapping("/battle")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> executeBattle(@RequestParam("PlayerID") String PlayerID,
            @RequestParam("SkillID") String SkillID,
            @RequestParam(value = "targetIndex", required = false) Integer targetIndex) {
        System.out.println(
                "=== 전투 실행 단계 - Player : " + PlayerID + ", Skill : " + SkillID + ", Target : " + targetIndex + " ===");
        try {
            Map<String, Object> currentStatus = service.getBattleStatus(PlayerID);
            Boolean needsPlayerInput = (Boolean) currentStatus.get("needsPlayerInput");

            if (needsPlayerInput == null || !needsPlayerInput) {
                Map<String, Object> errorMap = new HashMap<>();
                errorMap.put("error", "현재 플레이어 턴이 아닙니다");
                errorMap.put("currentStatus", currentStatus);
                return ResponseEntity.badRequest().body(errorMap);
            }

            SkillDto skill = getSkillInfo(SkillID);
            if (skill == null) {
                Map<String, Object> errorMap = new HashMap<>();
                errorMap.put("error", "존재하지 않는 스킬입니다 : " + SkillID);
                return ResponseEntity.badRequest().body(errorMap);
            }

            BattleResultDto battleResult = service.processNextAction(PlayerID, skill, targetIndex);
            Map<String, Object> updateStatus = service.getBattleStatus(PlayerID);
            boolean battleEnded = checkBattleEndCondition(updateStatus);

            // Map.of 대신 HashMap 사용
            Map<String, Object> response = new HashMap<>();
            response.put("stage", battleEnded ? "battleEnded" : "battleContinue");
            response.put("battleResult", battleResult);
            response.put("updateStatus", updateStatus);
            response.put("battleEnded", battleEnded);
            response.put("needsPlayerInput", updateStatus.get("needsPlayerInput"));
            response.put("nextAction", battleEnded ? "goToEnd" : "waitForNextInput");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("error", "전투 실행 중 오류 발생 : " + e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @PostMapping("/spawn-boss")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> spawnBoss(@RequestParam("PlayerID") String PlayerID,
            @RequestParam("BossID") Integer BossID) {
        System.out.println("=== 보스 소환 요청 - Player: " + PlayerID + ", BossID: " + BossID + " ===");
        try {
            BattleSession currentSession = SessionMemory.get(PlayerID);
            if (currentSession == null) {
                Map<String, Object> errorMap = new HashMap<>();
                errorMap.put("error", "활성화된 전투 세션이 없습니다. 먼저 전투를 시작하세요.");
                return ResponseEntity.badRequest().body(errorMap);
            }

            MonsterDto bossData = getBossMonsterData(BossID);
            if (bossData == null) {
                Map<String, Object> errorMap = new HashMap<>();
                errorMap.put("error", "존재하지 않는 보스 몬스터입니다: " + BossID);
                return ResponseEntity.badRequest().body(errorMap);
            }

            currentSession.getEnemy().clear();
            
            BattleMonsterUnit bossMonster = new BattleMonsterUnit(bossData);
            currentSession.getEnemy().add(bossMonster);
            
            System.out.println("👑 보스 소환 완료: " + bossMonster.getName());
            System.out.println("   HP: " + bossMonster.getHp() + "/" + bossMonster.getMax_hp());
            System.out.println("   특수능력: " + bossMonster.getSpecial());

            Map<String, Object> battleStatus = service.getBattleStatus(PlayerID);

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("stage", "bossSpawned");
            responseMap.put("message", bossMonster.getName() + "이(가) 소환되었습니다!");
            responseMap.put("battleStatus", battleStatus);
            responseMap.put("spawnResult", Map.of(
                "bossName", bossMonster.getName(),
                "bossID", BossID,
                "bossHP", bossMonster.getHp(),
                "bossMaxHP", bossMonster.getMax_hp(),
                "bossSpecial", bossMonster.getSpecial(),
                "message", "강력한 보스 몬스터가 나타났습니다!"
            ));
            
            return ResponseEntity.ok(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("error", "보스 소환 중 오류 발생: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    private MonsterDto getBossMonsterData(Integer bossID) {
        switch (bossID) {
            case 100001:
                return createBossMonster(100001, "불꽃의 제왕", "Fire", "Fire", 
                    300, 350, 18, 25, 3, "FlameRage", 
                    "화염을 다스리는 고대의 제왕. 분노할수록 더욱 강력해진다.");
                    
            case 100002:
                return createBossMonster(100002, "심해의 군주", "Water", "Water", 
                    280, 320, 15, 20, 8, "TidalWave", 
                    "깊은 바다에서 온 신비로운 존재. 파도를 조종하여 적을 압도한다.");
                    
            case 100003:
                return createBossMonster(100003, "대지의 수호자", "Grass", "Grass", 
                    400, 450, 12, 18, 5, "NatureHeal", 
                    "고대 숲의 수호자. 자연의 힘으로 스스로를 치유하며 싸운다.");
                    
            default:
                return null;
        }
    }

    private MonsterDto createBossMonster(int id, String name, String session, String element,
            int minHp, int maxHp, int minAtk, int maxAtk, int luck, String special, String description) {
        MonsterDto boss = new MonsterDto();
        boss.setMonsterID(id);
        boss.setName(name);
        boss.setSession(session);
        boss.setType("Boss");
        boss.setElement(element);
        boss.setMin_hp(minHp);
        boss.setMax_hp(maxHp);
        boss.setMin_atk(minAtk);
        boss.setMax_atk(maxAtk);
        boss.setLuck(luck);
        boss.setSpecial(special);
        boss.setDescription(description);
        return boss;
    }

    @PostMapping("/end")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> endBattle(@RequestParam("PlayerID") String PlayerID) {
        System.out.println("=== 전투 종료 단계 - Player : " + PlayerID + " ===");
        try {
            Map<String, Object> finalStatus = service.getBattleStatus(PlayerID);
            boolean playerAlive = (Integer) finalStatus.get("playerHp") > 0;
            boolean hasAliveMonsters = !((List<?>) finalStatus.get("aliveMonsters")).isEmpty();

            String battleResult;
            Map<String, Object> rewards = new HashMap<>(); // 빈 HashMap 생성

            if (playerAlive && !hasAliveMonsters) {
                battleResult = "Victory";
                System.out.println("플레이어 승리!");
            } else if (!playerAlive) {
                battleResult = "Defeat";
                rewards.put("message", "패배하였습니다.");
                System.out.println("플레이어 패배");
            } else {
                Map<String, Object> errorMap = new HashMap<>();
                errorMap.put("error", "비정상적인 전투 종료 상태");
                errorMap.put("finalStatus", finalStatus);
                return ResponseEntity.badRequest().body(errorMap);
            }

            cleanupBattleSession(PlayerID);

            // Map.of 대신 HashMap 사용
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("stage", "completed");
            responseMap.put("battleResult", battleResult);
            responseMap.put("rewards", rewards);
            responseMap.put("finalStatus", finalStatus);
            responseMap.put("message", battleResult.equals("Victory") 
                    ? "전투에서 승리하였습니다." 
                    : "전투에서 패배하였습니다.");
            
            return ResponseEntity.ok(responseMap);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("error", "전투 종료 중 오류 발생 : " + e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    @GetMapping("/status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getBattleStatus(@RequestParam("PlayerID") String PlayerID) {
        try {
            Map<String, Object> status = service.getBattleStatus(PlayerID);

            if (status.containsKey("error")) {
                return ResponseEntity.badRequest().body(status);
            }

            // ⭐ 몬스터 상세 정보 추가
            try {
                Map<String, Object> sessionInfo = getSessionInfo(PlayerID);
                if (sessionInfo != null && sessionInfo.containsKey("monsterDetails")) {
                    status.put("monsterDetails", sessionInfo.get("monsterDetails"));
                }
            } catch (Exception sessionException) {
                // 세션 정보를 가져올 수 없을 때는 기본 정보만 반환
                System.out.println("세션 정보 조회 실패: " + sessionException.getMessage());
            }

            return ResponseEntity.ok(status);
        } catch (Exception e) {
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("error", "상태 조회 중 오류 발생 : " + e.getMessage());
            return ResponseEntity.badRequest().body(errorMap);
        }
    }

    // BattleService의 getSessionInfo 메서드 구현
    public Map<String, Object> getSessionInfo(String playerID) {
        Map<String, Object> sessionInfo = new HashMap<>();
        
        try {
            BattleSession session = SessionMemory.get(playerID);
            if (session != null && session.getEnemy() != null) {
                List<Map<String, Object>> monsterDetails = new ArrayList<>();
                
                for (BattleMonsterUnit monster : session.getEnemy()) {
                    if (monster.isAlive()) {
                        Map<String, Object> monsterInfo = new HashMap<>();
                        monsterInfo.put("name", monster.getName());
                        monsterInfo.put("hp", monster.getHp());
                        monsterInfo.put("maxHp", monster.getMax_hp());
                        monsterInfo.put("element", monster.getElement());
                        monsterInfo.put("special", monster.getSpecial());
                        monsterDetails.add(monsterInfo);
                    }
                }
                
                sessionInfo.put("monsterDetails", monsterDetails);
                sessionInfo.put("sessionExists", true);
            } else {
                sessionInfo.put("sessionExists", false);
                sessionInfo.put("monsterDetails", new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("세션 정보 조회 중 오류 발생: " + e.getMessage(), e);
            sessionInfo.put("error", "세션 정보 조회 실패: " + e.getMessage());
            sessionInfo.put("sessionExists", false);
            sessionInfo.put("monsterDetails", new ArrayList<>());
        }
        
        return sessionInfo;
    }

    private SkillDto getSkillInfo(String skillID) {
        return skillservice.getSkillInfo(skillID);
    }

    private boolean checkBattleEndCondition(Map<String, Object> status) {
        Integer playerHp = (Integer) status.get("playerHp");
        List<?> aliveMonsters = (List<?>) status.get("aliveMonsters");

        return playerHp <= 0 || aliveMonsters.isEmpty();
    }

    private void cleanupBattleSession(String PlayerID) {
        System.out.println("전투 세션 정리 완료 : " + PlayerID);
        SessionMemory.remove(PlayerID);
    }
}
