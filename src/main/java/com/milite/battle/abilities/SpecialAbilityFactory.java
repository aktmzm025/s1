// src/main/java/com/milite/battle/abilities/SpecialAbilityFactory.java
package com.milite.battle.abilities;

import java.util.*;

public class SpecialAbilityFactory {
	private static final Map<String, SpecialAbility> abilities = new HashMap<>();

	static {
		// 기존 특수능력들
		abilities.put("Swift", new SwiftAbility());
		abilities.put("DoubleAttack", new DoubleAttackAbility());
		abilities.put("Recovery", new RecoveryAbility());
		abilities.put("BraveBite", new BraveBiteAbility());
		abilities.put("FormChange", new FormChangeAbility());
		abilities.put("ThreeChance", new ThreeChanceAbility());
		abilities.put("FlameArmor", new FlameArmorAbility());
		abilities.put("PropertyChange", new PropertyChangeAbility());
		abilities.put("ThreeStack", new ThreeStackAbility());
		abilities.put("Immun", new ImmunAbility());
		abilities.put("BloodSuck", new BloodSuckAbility());
		abilities.put("servat", new SummonAbility());
		abilities.put("Blind", new BlindAbility());
		
		// 🆕 새로 추가: 통합 보스 특수능력들
		abilities.put("InfernoBoss", new UnifiedBossAbility("InfernoBoss"));
		abilities.put("KrakenBoss", new UnifiedBossAbility("KrakenBoss"));
		abilities.put("EntBoss", new UnifiedBossAbility("EntBoss"));
	}

	public static SpecialAbility getAbility(String specialName) {
		return abilities.get(specialName);
	}
	
	// 🆕 보스 몬스터인지 확인하는 헬퍼 메서드
	public static boolean isBossAbility(String specialName) {
		return specialName != null && (
			specialName.equals("InfernoBoss") || 
			specialName.equals("KrakenBoss") || 
			specialName.equals("EntBoss")
		);
	}
}