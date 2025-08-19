// src/main/java/com/milite/battle/abilities/UnifiedBossAbility.java
package com.milite.battle.abilities;

import com.milite.battle.BattleContext;
import com.milite.battle.BattleMonsterUnit;
import com.milite.battle.BattleUnit;
import com.milite.util.CommonUtil;
import com.milite.util.KoreanUtil;

public class UnifiedBossAbility implements SpecialAbility {
	private final String bossType;
	
	public UnifiedBossAbility(String bossType) {
		this.bossType = bossType;
	}

	@Override
	public void onAttack(BattleUnit attacker, BattleUnit target, BattleContext context) {
		// 공격 시도 시 발동하는 보스 기믹들
		switch (bossType) {
		case "InfernoBoss":
			// 인페르노 드래곤: 30% 확률로 화염 브레스 (광역 화상)
			if (CommonUtil.Dice(100) <= 30) {
				context.addStatusEffect(target, "Burn", 3);
				context.addLogEntry(attacker.getName(), "boss_skill",
					attacker.getName() + "이(가) 화염 브레스를 내뿜었습니다! 🔥🌊");
			}
			break;
			
		case "KrakenBoss":
			// 크라켄 킹: 25% 확률로 촉수 연타
			if (CommonUtil.Dice(100) <= 25) {
				context.addExtraAttack(attacker, target);
				context.addExtraAttack(attacker, target);
				context.addLogEntry(attacker.getName(), "boss_skill",
					attacker.getName() + "이(가) 거대한 촉수로 연속 공격을 시도합니다! 🐙💥");
			}
			break;
			
		case "EntBoss":
			// 엔트 로드: 40% 확률로 가시 공격 (독 부여)
			if (CommonUtil.Dice(100) <= 40) {
				context.addStatusEffect(target, "Poison", 4);
				context.addLogEntry(attacker.getName(), "boss_skill",
					attacker.getName() + "이(가) 독성 가시를 발사합니다! 🌿☠️");
			}
			break;
		}
	}

	@Override
	public void onHit(BattleUnit attacker, BattleUnit target, int damageDealt, BattleContext context) {
		// 공격 명중 시 발동하는 보스 기믹들
		switch (bossType) {
		case "InfernoBoss":
			// 인페르노 드래곤: 명중 시 자신 회복
			if (damageDealt > 0) {
				int healAmount = damageDealt / 3;
				if (healAmount > 0) {
					context.healUnit(attacker, healAmount);
					context.addLogEntry(attacker.getName(), "boss_skill",
						attacker.getName() + "이(가) 화염의 힘으로 " + healAmount + "만큼 회복했습니다! 🔥❤️");
				}
			}
			break;
			
		case "KrakenBoss":
			// 크라켄 킹: 명중 시 20% 확률로 빙결 부여
			if (CommonUtil.Dice(100) <= 20) {
				context.addStatusEffect(target, "Freeze", 2);
				context.addLogEntry(attacker.getName(), "boss_skill",
					attacker.getName() + "의 차가운 바닷물이 " + target.getName() + "을(를) 얼려버립니다! 🧊");
			}
			break;
			
		case "EntBoss":
			// 엔트 로드: 명중 시 자연의 축복으로 회복
			int healAmount = 8;
			context.healUnit(attacker, healAmount);
			context.addLogEntry(attacker.getName(), "boss_skill",
				attacker.getName() + "이(가) 자연의 축복으로 " + healAmount + "만큼 회복했습니다! 🌿💚");
			break;
		}
	}

	@Override
	public void onDefensePerHit(BattleUnit defender, BattleUnit attacker, int damage, BattleContext context) {
		// 피격 시마다 발동하는 보스 기믹들
		switch (bossType) {
		case "InfernoBoss":
			// 인페르노 드래곤: 피격 시 화염 갑옷 (반사 데미지)
			if (attacker != null && attacker.isAlive()) {
				int reflectDamage = 5;
				context.addReflectDamage(attacker, reflectDamage);
				context.addLogEntry(defender.getName(), "boss_skill",
					defender.getName() + "의 화염 갑옷이 " + attacker.getName() + "을(를) 태웠습니다! 🔥🛡️");
			}
			break;
			
		case "KrakenBoss":
			// 크라켄 킹: 피격 시 15% 확률로 물 장벽 생성 (다음 공격 무효화)
			if (CommonUtil.Dice(100) <= 15) {
				context.addLogEntry(defender.getName(), "boss_skill",
					defender.getName() + "이(가) 물의 장벽을 생성했습니다! 다음 공격을 막을 수 있습니다! 💧🛡️");
				// 실제 구현에서는 방어 버프 등으로 처리
			}
			break;
			
		case "EntBoss":
			// 엔트 로드: 피격 시 뿌리 얽매기 (공격자 행동 제한)
			if (attacker != null && attacker.isAlive() && CommonUtil.Dice(100) <= 25) {
				context.addStatusEffect(attacker, "Stun", 1);
				context.addLogEntry(defender.getName(), "boss_skill",
					defender.getName() + "의 뿌리가 " + attacker.getName() + "을(를) 얽매었습니다! 🌿💫");
			}
			break;
		}
	}

	@Override
	public void onDefensePerTurn(BattleUnit defender, BattleUnit attacker, int totalDamage, BattleContext context) {
		// 턴당 한 번 발동하는 보스 기믹들
		BattleMonsterUnit boss = (BattleMonsterUnit) defender;
		
		switch (bossType) {
		case "InfernoBoss":
			// 인페르노 드래곤: 피격 후 분노 상태 (다음 턴 공격력 증가)
			if (totalDamage > 20) {
				context.addLogEntry(defender.getName(), "boss_skill",
					defender.getName() + "이(가) 분노로 인해 더욱 강해집니다! 다음 공격이 강화됩니다! 🔥😡");
				// 실제로는 임시 버프 시스템으로 구현
			}
			break;
			
		case "KrakenBoss":
			// 크라켄 킹: 일정 피해 받으면 바다 소환 (회복)
			if (totalDamage > 15) {
				int healAmount = 12;
				context.healUnit(defender, healAmount);
				context.addLogEntry(defender.getName(), "boss_skill",
					defender.getName() + "이(가) 바다의 힘을 끌어와 " + healAmount + "만큼 회복했습니다! 🌊💙");
			}
			break;
			
		case "EntBoss":
			// 엔트 로드: HP가 50% 이하일 때 광역 가시 공격
			if (boss.getHp() <= boss.getMax_hp() / 2) {
				context.addLogEntry(defender.getName(), "boss_skill",
					defender.getName() + "이(가) 절망적인 상황에서 모든 힘을 발휘합니다! 🌿⚡");
				// 광역 독 공격 예약
				if (attacker != null && attacker.isAlive()) {
					context.addStatusEffect(attacker, "Poison", 3);
				}
			}
			break;
		}
	}

	@Override
	public void onTurnStart(BattleUnit unit, BattleContext context) {
		// 턴 시작 시 발동하는 보스 기믹들
		BattleMonsterUnit boss = (BattleMonsterUnit) unit;
		
		switch (bossType) {
		case "InfernoBoss":
			// 인페르노 드래곤: 턴마다 화염 오라로 회복
			int fireHeal = 6;
			context.healUnit(unit, fireHeal);
			context.addLogEntry(unit.getName(), "boss_skill",
				unit.getName() + "이(가) 화염 오라로 " + fireHeal + "만큼 회복했습니다! 🔥✨");
			break;
			
		case "KrakenBoss":
			// 크라켄 킹: 턴마다 물의 축복 (상태이상 정화)
			if (boss.getStatusEffects() != null && !boss.getStatusEffects().isEmpty()) {
				boss.getStatusEffects().clear();
				context.addLogEntry(unit.getName(), "boss_skill",
					unit.getName() + "이(가) 물의 축복으로 모든 상태이상을 정화했습니다! 💧✨");
			}
			break;
			
		case "EntBoss":
			// 엔트 로드: 턴마다 자연 회복
			int natureHeal = 8;
			context.healUnit(unit, natureHeal);
			context.addLogEntry(unit.getName(), "boss_skill",
				unit.getName() + "이(가) 자연의 생명력으로 " + natureHeal + "만큼 회복했습니다! 🌿💚");
			break;
		}
	}

	@Override
	public void onTurnEnd(BattleUnit unit, BattleContext context) {
		// 턴 종료 시 발동하는 보스 기믹들
		switch (bossType) {
		case "InfernoBoss":
			// 인페르노 드래곤: 턴 종료 시 화염 방출 (광역 화상 위험)
			if (CommonUtil.Dice(100) <= 20) {
				context.addLogEntry(unit.getName(), "boss_skill",
					unit.getName() + "이(가) 주변에 화염을 방출합니다! 다음 턴이 위험할 것 같습니다! 🔥💥");
			}
			break;
			
		case "KrakenBoss":
			// 크라켄 킹: 턴 종료 시 바다 폭풍 준비
			if (CommonUtil.Dice(100) <= 25) {
				context.addLogEntry(unit.getName(), "boss_skill",
					unit.getName() + "이(가) 바다 폭풍을 준비하고 있습니다! 🌊⛈️");
			}
			break;
			
		case "EntBoss":
			// 엔트 로드: 턴 종료 시 씨앗 흩뿌리기 (지연 공격)
			if (CommonUtil.Dice(100) <= 30) {
				context.addLogEntry(unit.getName(), "boss_skill",
					unit.getName() + "이(가) 독성 씨앗을 흩뿌렸습니다! 🌿🌱");
			}
			break;
		}
	}

	@Override
	public String getName() {
		return bossType;
	}
	
	// 보스 타입 확인 메서드
	public static boolean isBossMonster(BattleUnit unit) {
		if (unit instanceof BattleMonsterUnit) {
			BattleMonsterUnit monster = (BattleMonsterUnit) unit;
			String special = monster.getSpecial();
			return special != null && (special.equals("InfernoBoss") || 
									 special.equals("KrakenBoss") || 
									 special.equals("EntBoss"));
		}
		return false;
	}
	
	// 보스별 특별 메시지
	public String getBossIntroMessage() {
		switch (bossType) {
		case "InfernoBoss":
			return "🔥 고대 화염의 왕, 인페르노 드래곤이 나타났습니다! 그 눈빛에서 지옥의 불꽃이 타오르고 있습니다!";
		case "KrakenBoss":
			return "🐙 바다의 지배자, 크라켄 킹이 등장했습니다! 거대한 촉수가 바다를 휘젓고 있습니다!";
		case "EntBoss":
			return "🌳 고대 숲의 수호자, 엔트 로드가 각성했습니다! 대지가 그의 분노로 진동하고 있습니다!";
		default:
			return "💀 강력한 보스 몬스터가 나타났습니다!";
		}
	}
}