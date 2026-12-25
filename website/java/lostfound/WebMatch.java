package lostfound;

import org.teavm.jso.JSExport;
import org.teavm.jso.JSProperty;

// An item that looks like another one
public class WebMatch {
    private Match match;

    WebMatch(Match match) {
        this.match = match;
    }

    @JSExport @JSProperty
    public WebItem getItem() { return new WebItem(match.getItem()); }

    @JSExport @JSProperty
    public int getScore() { return match.getScore(); }

    @JSExport @JSProperty
    public String getReason() { return match.getReason(); }
}
