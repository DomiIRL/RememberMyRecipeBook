package dev.svrt.domiirl.recipebook.sync;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public final class JsonGuard {

	// Gson recurses per nesting level, so a payload like [[[[... overflows the stack before it fails to parse
	private static final int MAX_DEPTH = 32;

	private JsonGuard() {
	}

	public static JsonObject parseObject(String json) {
		if (!shallowObject(json)) {
			return null;
		}
		try {
			return JsonParser.parseString(json).getAsJsonObject();
		} catch (Exception exception) {
			return null;
		}
	}

	static boolean shallowObject(String json) {
		int depth = 0;
		boolean inString = false;
		boolean first = true;
		for (int i = 0; i < json.length(); i++) {
			char c = json.charAt(i);
			if (first) {
				if (Character.isWhitespace(c)) {
					continue;
				}
				if (c != '{') {
					return false;
				}
				first = false;
			}
			if (inString) {
				if (c == '\\') {
					i++;
				} else if (c == '"') {
					inString = false;
				}
			} else if (c == '"') {
				inString = true;
			} else if (c == '{' || c == '[') {
				if (++depth > MAX_DEPTH) {
					return false;
				}
			} else if (c == '}' || c == ']') {
				depth--;
			}
		}
		return !first;
	}

}
