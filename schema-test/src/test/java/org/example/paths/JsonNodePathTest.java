package org.example.paths;

import com.networknt.schema.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonNodePathTest {

    @Test
    void rootPath_jsonPointer_emptyString() {
        JsonNodePath root = new JsonNodePath(PathType.JSON_POINTER);
        assertEquals("", root.toString());
    }

    @Test
    void appendStringSegments() {
        JsonNodePath path = new JsonNodePath(PathType.JSON_POINTER)
                .append("properties").append("name");
        assertEquals("/properties/name", path.toString());
    }

    @Test
    void appendIndex() {
        JsonNodePath path = new JsonNodePath(PathType.JSON_POINTER)
                .append("items").append(0);
        assertEquals("/items/0", path.toString());
    }

    @Test
    void getNameCount() {
        JsonNodePath path = new JsonNodePath(PathType.JSON_POINTER)
                .append("data").append("users").append(0).append("email");
        assertEquals(4, path.getNameCount());
    }

    @Test
    void getElement() {
        JsonNodePath path = new JsonNodePath(PathType.JSON_POINTER)
                .append("data").append("users");
        assertEquals("data", path.getElement(0));
        assertEquals("users", path.getElement(1));
    }

    @Test
    void getParent() {
        JsonNodePath path = new JsonNodePath(PathType.JSON_POINTER)
                .append("data").append("users").append("email");
        JsonNodePath parent = path.getParent();
        assertEquals("/data/users", parent.toString());
    }

    @Test
    void jsonPathType() {
        JsonNodePath path = new JsonNodePath(PathType.JSON_PATH)
                .append("data").append("users").append(0).append("name");
        assertEquals("$.data.users[0].name", path.toString());
    }

    @Test
    void equality() {
        JsonNodePath p1 = new JsonNodePath(PathType.JSON_POINTER).append("a").append("b");
        JsonNodePath p2 = new JsonNodePath(PathType.JSON_POINTER).append("a").append("b");
        assertEquals(p1, p2);
    }

    @Test
    void startsWith() {
        JsonNodePath path = new JsonNodePath(PathType.JSON_POINTER).append("a").append("b").append("c");
        JsonNodePath prefix = new JsonNodePath(PathType.JSON_POINTER).append("a").append("b");
        assertTrue(path.startsWith(prefix));
    }
}
