package rd.dru;

import java.util.Locale;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;

import rd.dru.config.Config;
import rd.dru.config.Lang;
import rd.dru.nms.VersionChecker;

/**
 * 
 * @author Dru_TNT
 *
 */
public class PlayerManager {
	
	public enum OptionType {
		Farming,
		Mining,
		Logging
	}
	
	/**
	 * 
	 * @param player
	 * @param harvest type
	 * @return true if the player should trigger this harvest
	 */
	public static boolean isEnable(Player p,OptionType type) {
//		return true;
		return !hasOffMeta(p,type)&&p.hasPermission("superharvest."+type.toString().toLowerCase());
	}
	
	public static boolean hasOffMeta(Player p, OptionType type) {
		return p.hasMetadata("disable-"+type.toString())==SuperHarvest.getSuperConfig().defaultOn;
	}
	public static void setOnMeta(Player p,OptionType type, boolean on) {
		if(on==SuperHarvest.getSuperConfig().defaultOn) {
			p.removeMetadata("disable-"+type.toString(), SuperHarvest.getInstance());
		} else {
			p.setMetadata("disable-"+type.toString(), new FixedMetadataValue(SuperHarvest.getInstance(), "disable"));
		}
	}
	
	public static boolean isSneakingMode(Player p) {
		return p.hasMetadata("enable-sneaking")&&!p.getMetadata("enable-sneaking").isEmpty()? p.getMetadata("enable-sneaking").get(0).asBoolean() :
			SuperHarvest.getSuperConfig().defaultSneaking;
	}
	
	public static boolean shouldNotify(Player p) {
		return !p.hasMetadata("disable-notify");
	}
	
	public static boolean toggle(Player p) {
		boolean on = hasOffMeta(p, OptionType.Farming);
		p.sendMessage(""+ChatColor.GREEN+getLang(p).toggleAll.replace("{0}", Helper.tranEnable(p, on)));
		
		
		set(p, OptionType.Farming, on);
		set(p, OptionType.Mining, on);
		set(p, OptionType.Logging, on);
		
		return on;
	}
	
	public static void set(Player p, OptionType type, boolean on) {
		setOnMeta(p, type, on);
//		if(!on)
//			p.setMetadata("disable-"+type.toString(), new FixedMetadataValue(SuperHarvest.getInstance(), "disable"));
//		else 
//			p.removeMetadata("disable-"+type.toString(), SuperHarvest.getInstance());
	}
	
	public static boolean toggle(Player p, OptionType type) {
		boolean on = hasOffMeta(p, type);
		p.sendMessage(""+ChatColor.GREEN+getLang(p).toggle.replace("{1}", Helper.tranEnable(p, on)).replace("{0}", Helper.trans(p, type)));

		set(p, type, on);
	
		return on;
	}

	public static void toggleNotify(Player p) {
		boolean on = p.hasMetadata("disable-notify");
		p.sendMessage(getLang(p).notifyStatus.replace("{0}", Helper.tranEnable(p, on)));
		if(!on)
			p.setMetadata("disable-notify",  new FixedMetadataValue(SuperHarvest.getInstance(), "disable"));
		else 
			p.removeMetadata("disable-notify", SuperHarvest.getInstance());
	}
	
	public static void toggleMode(Player p) {
		Config c = SuperHarvest.getSuperConfig();
		boolean on = p.hasMetadata("enable-sneaking") ? p.getMetadata("enable-sneaking").get(0).asBoolean() :
			c.defaultSneaking;
		
		p.sendMessage(!on ? getLang(p).sneakingMode : getLang(p).classicMode);
		p.setMetadata("enable-sneaking",  new FixedMetadataValue(SuperHarvest.getInstance(), !on));
	}
	
	public static void setLang(Player p, String lang) {
		if(lang.equals("default"))
			p.removeMetadata("language", SuperHarvest.getInstance());
		else
			p.setMetadata("language", new FixedMetadataValue(SuperHarvest.getInstance(), lang));
		p.sendMessage(getLang(p).toggleLang.replace("{0}", lang));		
	}
	
	public static Lang getLang(Player p) {
		return SuperHarvest.getSuperConfig().getLang(getLanguage(p));
	}
	
	private static String getLanguage(Player p) {
		if(p.hasMetadata("language"))
			return p.getMetadata("language").stream().filter(m->m.getOwningPlugin().equals(SuperHarvest.getInstance())).findFirst().get().asString();
		else if(SuperHarvest.getSuperConfig().autoLang)
			return locale(p);
		else
			return Config.language;
		}

	private static final boolean legacyLocale = VersionChecker.getCurrentVersion().getId() < 13;

	private static String locale(Player p) {
		if(!legacyLocale)
			return p.getLocale();
		try {
			return String.valueOf(Player.Spigot.class.getMethod("getLocale").invoke(p.spigot())).toLowerCase(Locale.ROOT);
		} catch (ReflectiveOperationException e) {
			return Config.language;
		}
	}
	
	

	
}
