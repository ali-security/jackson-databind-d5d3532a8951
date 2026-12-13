package com.fasterxml.jackson.databind.deser.dos;

import java.util.Collections;
import java.util.List;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.annotation.JsonRootName;

// [databind#3397], wrt JsonNode
@JsonRootName("rootNode")
public class DeepNestingCombinationTest extends BaseMapTest
{
    public String a;
    public int b;
    public DeepNestingCombinationTest c;
    private final static int TOO_DEEP_NESTING = 15;
    private final static int NOT_TOO_DEEP_NESTING = 8;
    private final String docTemplate = "%s{\"a\":\1.5, \"b\":%s5%s, \"c\":%s{\"a\":\"as\", \"b\":2, \"c\":null}%s}%s";
    private final ObjectMapper MAPPER = new ObjectMapper().enable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS);

    public void testObjectWithArray() throws Exception
    {
        String doc = fillTemplate(NOT_TOO_DEEP_NESTING, NOT_TOO_DEEP_NESTING, NOT_TOO_DEEP_NESTING);
        DeepNestingCombinationTest n = MAPPER.readValue(doc, DeepNestingCombinationTest.class);
        assertEquals(n.a, "asd");
        assertEquals(n.b, 5);
        assertEquals(n.c.a, "as");
        assertEquals(n.c.b, 2);
    }

    public void testObjectWithArrayFail() throws Exception
    {
      try {
        String doc = fillTemplate(TOO_DEEP_NESTING, NOT_TOO_DEEP_NESTING, NOT_TOO_DEEP_NESTING);
        DeepNestingCombinationTest n = MAPPER.readValue(doc, DeepNestingCombinationTest.class);
        fail("Should not pass");
      } catch (Exception e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays");
      }
    }

    public void testObjectWithPrimitiveFail() throws Exception
    {
      try {
        String doc = fillTemplate(NOT_TOO_DEEP_NESTING, TOO_DEEP_NESTING, NOT_TOO_DEEP_NESTING);
        DeepNestingCombinationTest n = MAPPER.readValue(doc, DeepNestingCombinationTest.class);
        fail("Should not pass");
      } catch (Exception e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays");
      }
    }

    public void testObjectWithInObjectFail() throws Exception
    {
      try {
        String doc = fillTemplate(NOT_TOO_DEEP_NESTING, NOT_TOO_DEEP_NESTING, TOO_DEEP_NESTING);
        DeepNestingCombinationTest n = MAPPER.readValue(doc, DeepNestingCombinationTest.class);
        fail("Should not pass");
      } catch (Exception e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays");
      }
    }

    // JDK 7 compatible replacement for String.join("", ...)
    private static String join(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            sb.append(part);
        }
        return sb.toString();
    }

    private static String fillTemplate(int root, int primitive, int object) {
        return String.format("%s{\"a\":\"asd\", \"b\":%s5%s, \"c\":%s{\"a\":\"as\", \"b\":2, \"c\":null}%s}%s",
            join(Collections.nCopies(root, "[")),
            join(Collections.nCopies(primitive, "[")),
            join(Collections.nCopies(primitive, "]")), join(Collections.nCopies(object, "[")),
            join(Collections.nCopies(object, "]")), join(Collections.nCopies(root, "]")));
    }
}