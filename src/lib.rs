use jni::{objects::{JClass, JString}, sys::jstring, JNIEnv};

/// Turns address-bar input into a URL. `ext:<slug>` installs a Firefox add-on.
pub fn to_url(input: &str) -> String {
    let s = input.trim();
    if let Some(slug) = s.strip_prefix("ext:") {
        format!("https://addons.mozilla.org/firefox/downloads/latest/{slug}/latest.xpi")
    } else if s.contains("://") || s.starts_with("about:") {
        s.into()
    } else if s.contains('.') && !s.contains(' ') {
        format!("https://{s}")
    } else {
        let q: String = s.bytes().map(|b| match b {
            b'a'..=b'z' | b'A'..=b'Z' | b'0'..=b'9' => (b as char).to_string(),
            _ => format!("%{b:02X}"),
        }).collect();
        format!("https://duckduckgo.com/?q={q}")
    }
}

#[no_mangle]
pub extern "system" fn Java_rb_Main_toUrl(mut env: JNIEnv, _: JClass, input: JString) -> jstring {
    let s: String = env.get_string(&input).map(Into::into).unwrap_or_default();
    env.new_string(to_url(&s)).map(|j| j.into_raw()).unwrap_or(std::ptr::null_mut())
}

#[cfg(test)]
mod tests {
    use super::to_url;
    #[test]
    fn urls() {
        assert_eq!(to_url(" example.com "), "https://example.com");
        assert_eq!(to_url("http://a.b"), "http://a.b");
        assert_eq!(to_url("a b&"), "https://duckduckgo.com/?q=a%20b%26");
        assert!(to_url("ext:ublock-origin").ends_with("/ublock-origin/latest.xpi"));
    }
}
