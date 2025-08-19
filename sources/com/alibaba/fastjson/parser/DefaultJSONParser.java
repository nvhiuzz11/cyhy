package com.alibaba.fastjson.parser;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.deserializer.ExtraProcessor;
import com.alibaba.fastjson.parser.deserializer.ExtraTypeProvider;
import com.alibaba.fastjson.parser.deserializer.FieldDeserializer;
import com.alibaba.fastjson.parser.deserializer.FieldTypeResolver;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.alibaba.fastjson.serializer.IntegerCodec;
import com.alibaba.fastjson.serializer.StringCodec;
import com.alibaba.fastjson.util.TypeUtils;
import java.io.Closeable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/* loaded from: classes.dex */
public class DefaultJSONParser implements Closeable {
    public static final int NONE = 0;
    public static final int NeedToResolve = 1;
    public static final int TypeNameRedirect = 2;
    public ParserConfig config;
    protected ParseContext contex;
    private ParseContext[] contextArray;
    private int contextArrayIndex;
    private DateFormat dateFormat;
    private String dateFormatPattern;
    protected List<ExtraProcessor> extraProcessors;
    protected List<ExtraTypeProvider> extraTypeProviders;
    public FieldTypeResolver fieldTypeResolver;
    public final JSONLexer lexer;
    public int resolveStatus;
    private List<ResolveTask> resolveTaskList;
    public final SymbolTable symbolTable;

    public String getDateFomartPattern() {
        return this.dateFormatPattern;
    }

    public DateFormat getDateFormat() {
        if (this.dateFormat == null) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(this.dateFormatPattern, this.lexer.locale);
            this.dateFormat = simpleDateFormat;
            simpleDateFormat.setTimeZone(this.lexer.timeZone);
        }
        return this.dateFormat;
    }

    public void setDateFormat(String str) {
        this.dateFormatPattern = str;
        this.dateFormat = null;
    }

    public void setDateFomrat(DateFormat dateFormat) {
        this.dateFormat = dateFormat;
    }

    public DefaultJSONParser(String str) {
        this(str, ParserConfig.global, JSON.DEFAULT_PARSER_FEATURE);
    }

    public DefaultJSONParser(String str, ParserConfig parserConfig) {
        this(new JSONLexer(str, JSON.DEFAULT_PARSER_FEATURE), parserConfig);
    }

    public DefaultJSONParser(String str, ParserConfig parserConfig, int i) {
        this(new JSONLexer(str, i), parserConfig);
    }

    public DefaultJSONParser(char[] cArr, int i, ParserConfig parserConfig, int i2) {
        this(new JSONLexer(cArr, i, i2), parserConfig);
    }

    public DefaultJSONParser(JSONLexer jSONLexer) {
        this(jSONLexer, ParserConfig.global);
    }

    public DefaultJSONParser(JSONLexer jSONLexer, ParserConfig parserConfig) {
        this.dateFormatPattern = JSON.DEFFAULT_DATE_FORMAT;
        this.contextArrayIndex = 0;
        this.resolveStatus = 0;
        this.extraTypeProviders = null;
        this.extraProcessors = null;
        this.fieldTypeResolver = null;
        this.lexer = jSONLexer;
        this.config = parserConfig;
        this.symbolTable = parserConfig.symbolTable;
        char c = jSONLexer.ch;
        char c2 = JSONLexer.EOI;
        if (c == '{') {
            int i = jSONLexer.bp + 1;
            jSONLexer.bp = i;
            jSONLexer.ch = i < jSONLexer.len ? jSONLexer.text.charAt(i) : c2;
            jSONLexer.token = 12;
            return;
        }
        if (jSONLexer.ch == '[') {
            int i2 = jSONLexer.bp + 1;
            jSONLexer.bp = i2;
            jSONLexer.ch = i2 < jSONLexer.len ? jSONLexer.text.charAt(i2) : c2;
            jSONLexer.token = 14;
            return;
        }
        jSONLexer.nextToken();
    }

    /* JADX WARN: Code restructure failed: missing block: B:130:0x0243, code lost:
    
        r3.nextToken(16);
     */
    /* JADX WARN: Code restructure failed: missing block: B:131:0x024a, code lost:
    
        if (r3.token != 13) goto L151;
     */
    /* JADX WARN: Code restructure failed: missing block: B:132:0x024c, code lost:
    
        r3.nextToken(16);
     */
    /* JADX WARN: Code restructure failed: missing block: B:133:0x024f, code lost:
    
        r0 = r19.config.getDeserializer(r7);
     */
    /* JADX WARN: Code restructure failed: missing block: B:134:0x0257, code lost:
    
        if ((r0 instanceof com.alibaba.fastjson.parser.JavaBeanDeserializer) == false) goto L136;
     */
    /* JADX WARN: Code restructure failed: missing block: B:135:0x0259, code lost:
    
        r16 = ((com.alibaba.fastjson.parser.JavaBeanDeserializer) r0).createInstance((com.alibaba.fastjson.parser.DefaultJSONParser) r19, r7);
     */
    /* JADX WARN: Code restructure failed: missing block: B:136:0x0262, code lost:
    
        r16 = null;
     */
    /* JADX WARN: Code restructure failed: missing block: B:137:0x0264, code lost:
    
        if (r16 != null) goto L145;
     */
    /* JADX WARN: Code restructure failed: missing block: B:139:0x0268, code lost:
    
        if (r7 != java.lang.Cloneable.class) goto L141;
     */
    /* JADX WARN: Code restructure failed: missing block: B:140:0x026a, code lost:
    
        r16 = new java.util.HashMap();
     */
    /* JADX WARN: Code restructure failed: missing block: B:142:0x0276, code lost:
    
        if ("java.util.Collections$EmptyMap".equals(r6) == false) goto L144;
     */
    /* JADX WARN: Code restructure failed: missing block: B:143:0x0278, code lost:
    
        r16 = java.util.Collections.emptyMap();
     */
    /* JADX WARN: Code restructure failed: missing block: B:144:0x027d, code lost:
    
        r16 = r7.newInstance();
     */
    /* JADX WARN: Code restructure failed: missing block: B:145:0x0281, code lost:
    
        if (r13 != false) goto L147;
     */
    /* JADX WARN: Code restructure failed: missing block: B:146:0x0283, code lost:
    
        r19.contex = r14;
     */
    /* JADX WARN: Code restructure failed: missing block: B:147:0x0285, code lost:
    
        return r16;
     */
    /* JADX WARN: Code restructure failed: missing block: B:148:0x0286, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:150:0x028e, code lost:
    
        throw new com.alibaba.fastjson.JSONException("create instance error", r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:151:0x028f, code lost:
    
        r19.resolveStatus = 2;
     */
    /* JADX WARN: Code restructure failed: missing block: B:152:0x0294, code lost:
    
        if (r19.contex == null) goto L156;
     */
    /* JADX WARN: Code restructure failed: missing block: B:154:0x0298, code lost:
    
        if ((r21 instanceof java.lang.Integer) != false) goto L156;
     */
    /* JADX WARN: Code restructure failed: missing block: B:155:0x029a, code lost:
    
        popContext();
     */
    /* JADX WARN: Code restructure failed: missing block: B:157:0x02a1, code lost:
    
        if (r20.size() <= 0) goto L162;
     */
    /* JADX WARN: Code restructure failed: missing block: B:158:0x02a3, code lost:
    
        r0 = com.alibaba.fastjson.util.TypeUtils.cast((java.lang.Object) r20, (java.lang.Class<java.lang.Object>) r7, r19.config);
        parseObject(r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:159:0x02ac, code lost:
    
        if (r13 != false) goto L161;
     */
    /* JADX WARN: Code restructure failed: missing block: B:160:0x02ae, code lost:
    
        r19.contex = r14;
     */
    /* JADX WARN: Code restructure failed: missing block: B:161:0x02b0, code lost:
    
        return r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:162:0x02b1, code lost:
    
        r0 = r19.config.getDeserializer(r7).deserialze(r19, r7, r21);
     */
    /* JADX WARN: Code restructure failed: missing block: B:163:0x02bb, code lost:
    
        if (r13 != false) goto L165;
     */
    /* JADX WARN: Code restructure failed: missing block: B:164:0x02bd, code lost:
    
        r19.contex = r14;
     */
    /* JADX WARN: Code restructure failed: missing block: B:165:0x02bf, code lost:
    
        return r0;
     */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:121:0x0213 A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:202:0x0347  */
    /* JADX WARN: Removed duplicated region for block: B:219:0x03a1  */
    /* JADX WARN: Removed duplicated region for block: B:221:0x03a5 A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:230:0x03ca  */
    /* JADX WARN: Removed duplicated region for block: B:293:0x04c4 A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:299:0x04d3 A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:301:0x04dc A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:302:0x04e0 A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:304:0x04e5 A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:313:0x04fc  */
    /* JADX WARN: Removed duplicated region for block: B:330:0x0561  */
    /* JADX WARN: Removed duplicated region for block: B:335:0x056e A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Removed duplicated region for block: B:417:0x04ee A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:419:0x0589 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:99:0x01d9 A[Catch: all -> 0x06b1, TryCatch #0 {all -> 0x06b1, blocks: (B:21:0x0067, B:24:0x0071, B:27:0x007a, B:31:0x008d, B:33:0x0097, B:36:0x009f, B:37:0x00c1, B:99:0x01d9, B:103:0x01eb, B:119:0x020a, B:122:0x0217, B:125:0x021e, B:127:0x0226, B:129:0x0238, B:130:0x0243, B:132:0x024c, B:133:0x024f, B:135:0x0259, B:140:0x026a, B:141:0x0270, B:143:0x0278, B:144:0x027d, B:149:0x0287, B:150:0x028e, B:151:0x028f, B:153:0x0296, B:155:0x029a, B:156:0x029d, B:158:0x02a3, B:162:0x02b1, B:168:0x02c5, B:170:0x02cd, B:172:0x02d4, B:174:0x02e3, B:176:0x02e7, B:178:0x02ed, B:181:0x02f2, B:183:0x02f6, B:203:0x0348, B:205:0x034c, B:209:0x0356, B:210:0x0370, B:185:0x02fd, B:187:0x0305, B:189:0x0309, B:190:0x030c, B:191:0x0318, B:194:0x0321, B:196:0x0325, B:197:0x0328, B:199:0x032c, B:200:0x0330, B:201:0x033c, B:211:0x0371, B:212:0x038f, B:215:0x0394, B:221:0x03a5, B:223:0x03ab, B:225:0x03b7, B:226:0x03bd, B:228:0x03c2, B:328:0x055b, B:332:0x0565, B:335:0x056e, B:339:0x0581, B:338:0x057b, B:343:0x058d, B:347:0x05a0, B:349:0x05a9, B:353:0x05bc, B:370:0x0604, B:352:0x05b6, B:356:0x05c7, B:360:0x05da, B:359:0x05d4, B:363:0x05e5, B:367:0x05f8, B:366:0x05f2, B:368:0x05ff, B:346:0x059a, B:374:0x060e, B:375:0x0628, B:229:0x03c6, B:236:0x03d6, B:240:0x03e5, B:244:0x03fc, B:246:0x0405, B:251:0x0412, B:252:0x0415, B:254:0x041f, B:256:0x0426, B:258:0x042a, B:266:0x043d, B:267:0x0457, B:255:0x0423, B:243:0x03f6, B:270:0x045c, B:274:0x046f, B:276:0x0480, B:280:0x0494, B:282:0x049a, B:285:0x04a0, B:287:0x04aa, B:289:0x04b2, B:293:0x04c4, B:296:0x04cc, B:297:0x04ce, B:299:0x04d3, B:301:0x04dc, B:304:0x04e5, B:305:0x04e8, B:307:0x04ee, B:309:0x04f5, B:316:0x0502, B:317:0x051c, B:302:0x04e0, B:277:0x048b, B:273:0x0469, B:320:0x0523, B:322:0x052f, B:325:0x0542, B:327:0x054e, B:376:0x0629, B:378:0x063a, B:379:0x063e, B:381:0x0647, B:386:0x0653, B:389:0x0660, B:390:0x067a, B:102:0x01e5, B:121:0x0213, B:41:0x00c9, B:45:0x00da, B:44:0x00d4, B:51:0x00ed, B:53:0x00f7, B:54:0x00fa, B:57:0x00ff, B:58:0x0117, B:68:0x012a, B:69:0x0130, B:71:0x0135, B:74:0x0142, B:75:0x0146, B:78:0x014c, B:79:0x0168, B:72:0x013a, B:80:0x0169, B:81:0x0185, B:87:0x018f, B:90:0x019e, B:91:0x01a4, B:92:0x01c6, B:93:0x01c7, B:95:0x01d0, B:391:0x067b, B:392:0x0695, B:393:0x0696, B:394:0x06b0), top: B:399:0x0067, inners: #1, #2 }] */
    /* JADX WARN: Type inference failed for: r19v0, types: [com.alibaba.fastjson.parser.DefaultJSONParser] */
    /* JADX WARN: Type inference failed for: r5v91, types: [java.util.Date] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final java.lang.Object parseObject(java.util.Map r20, java.lang.Object r21) {
        /*
            Method dump skipped, instructions count: 1719
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alibaba.fastjson.parser.DefaultJSONParser.parseObject(java.util.Map, java.lang.Object):java.lang.Object");
    }

    public <T> T parseObject(Class<T> cls) {
        return (T) parseObject(cls, (Object) null);
    }

    public <T> T parseObject(Type type) {
        return (T) parseObject(type, (Object) null);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> T parseObject(Type type, Object obj) {
        if (this.lexer.token == 8) {
            this.lexer.nextToken();
            return null;
        }
        if (this.lexer.token == 4) {
            if (type == byte[].class) {
                T t = (T) this.lexer.bytesValue();
                this.lexer.nextToken();
                return t;
            }
            if (type == char[].class) {
                String strStringVal = this.lexer.stringVal();
                this.lexer.nextToken();
                return (T) strStringVal.toCharArray();
            }
        }
        try {
            return (T) this.config.getDeserializer(type).deserialze(this, type, obj);
        } catch (JSONException e) {
            throw e;
        } catch (Exception e2) {
            throw new JSONException(e2.getMessage(), e2);
        }
    }

    public <T> List<T> parseArray(Class<T> cls) {
        ArrayList arrayList = new ArrayList();
        parseArray((Class<?>) cls, (Collection) arrayList);
        return arrayList;
    }

    public void parseArray(Class<?> cls, Collection collection) {
        parseArray((Type) cls, collection);
    }

    public void parseArray(Type type, Collection collection) {
        parseArray(type, collection, null);
    }

    public void parseArray(Type type, Collection collection, Object obj) {
        ObjectDeserializer deserializer;
        String strStringVal;
        if (this.lexer.token == 21 || this.lexer.token == 22) {
            this.lexer.nextToken();
        }
        if (this.lexer.token != 14) {
            throw new JSONException("exepct '[', but " + JSONToken.name(this.lexer.token) + ", " + this.lexer.info());
        }
        if (Integer.TYPE == type) {
            deserializer = IntegerCodec.instance;
            this.lexer.nextToken(2);
        } else if (String.class == type) {
            deserializer = StringCodec.instance;
            this.lexer.nextToken(4);
        } else {
            deserializer = this.config.getDeserializer(type);
            this.lexer.nextToken(12);
        }
        ParseContext parseContext = this.contex;
        if (!this.lexer.disableCircularReferenceDetect) {
            setContext(this.contex, collection, obj);
        }
        int i = 0;
        while (true) {
            try {
                if (this.lexer.token == 16) {
                    this.lexer.nextToken();
                } else if (this.lexer.token != 15) {
                    Object objDeserialze = null;
                    String string = null;
                    if (Integer.TYPE == type) {
                        collection.add(IntegerCodec.instance.deserialze(this, null, null));
                    } else if (String.class == type) {
                        if (this.lexer.token == 4) {
                            strStringVal = this.lexer.stringVal();
                            this.lexer.nextToken(16);
                        } else {
                            Object obj2 = parse();
                            if (obj2 != null) {
                                string = obj2.toString();
                            }
                            strStringVal = string;
                        }
                        collection.add(strStringVal);
                    } else {
                        if (this.lexer.token == 8) {
                            this.lexer.nextToken();
                        } else {
                            objDeserialze = deserializer.deserialze(this, type, Integer.valueOf(i));
                        }
                        collection.add(objDeserialze);
                        if (this.resolveStatus == 1) {
                            checkListResolve(collection);
                        }
                    }
                    if (this.lexer.token == 16) {
                        this.lexer.nextToken();
                    }
                    i++;
                } else {
                    this.contex = parseContext;
                    this.lexer.nextToken(16);
                    return;
                }
            } catch (Throwable th) {
                this.contex = parseContext;
                throw th;
            }
        }
    }

    public Object[] parseArray(Type[] typeArr) {
        Object objCast;
        Class<?> componentType;
        boolean zIsArray;
        int i = 8;
        if (this.lexer.token == 8) {
            this.lexer.nextToken(16);
            return null;
        }
        if (this.lexer.token != 14) {
            throw new JSONException("syntax error, " + this.lexer.info());
        }
        Object[] objArr = new Object[typeArr.length];
        if (typeArr.length == 0) {
            this.lexer.nextToken(15);
            if (this.lexer.token != 15) {
                throw new JSONException("syntax error, " + this.lexer.info());
            }
            this.lexer.nextToken(16);
            return new Object[0];
        }
        this.lexer.nextToken(2);
        int i2 = 0;
        while (i2 < typeArr.length) {
            if (this.lexer.token == i) {
                this.lexer.nextToken(16);
                objCast = null;
            } else {
                Type type = typeArr[i2];
                if (type == Integer.TYPE || type == Integer.class) {
                    if (this.lexer.token == 2) {
                        objCast = Integer.valueOf(this.lexer.intValue());
                        this.lexer.nextToken(16);
                    } else {
                        objCast = TypeUtils.cast(parse(), type, this.config);
                    }
                } else if (type == String.class) {
                    if (this.lexer.token == 4) {
                        objCast = this.lexer.stringVal();
                        this.lexer.nextToken(16);
                    } else {
                        objCast = TypeUtils.cast(parse(), type, this.config);
                    }
                } else {
                    if (i2 == typeArr.length - 1 && (type instanceof Class)) {
                        Class cls = (Class) type;
                        zIsArray = cls.isArray();
                        componentType = cls.getComponentType();
                    } else {
                        componentType = null;
                        zIsArray = false;
                    }
                    if (zIsArray && this.lexer.token != 14) {
                        ArrayList arrayList = new ArrayList();
                        ObjectDeserializer deserializer = this.config.getDeserializer(componentType);
                        if (this.lexer.token != 15) {
                            while (true) {
                                arrayList.add(deserializer.deserialze(this, type, null));
                                if (this.lexer.token != 16) {
                                    break;
                                }
                                this.lexer.nextToken(12);
                            }
                            if (this.lexer.token != 15) {
                                throw new JSONException("syntax error, " + this.lexer.info());
                            }
                        }
                        objCast = TypeUtils.cast(arrayList, type, this.config);
                    } else {
                        objCast = this.config.getDeserializer(type).deserialze(this, type, null);
                    }
                }
            }
            objArr[i2] = objCast;
            if (this.lexer.token == 15) {
                break;
            }
            if (this.lexer.token != 16) {
                throw new JSONException("syntax error, " + this.lexer.info());
            }
            if (i2 == typeArr.length - 1) {
                this.lexer.nextToken(15);
            } else {
                this.lexer.nextToken(2);
            }
            i2++;
            i = 8;
        }
        if (this.lexer.token != 15) {
            throw new JSONException("syntax error, " + this.lexer.info());
        }
        this.lexer.nextToken(16);
        return objArr;
    }

    public void parseObject(Object obj) {
        Object objDeserialze;
        Class<?> cls = obj.getClass();
        ObjectDeserializer deserializer = this.config.getDeserializer(cls);
        JavaBeanDeserializer javaBeanDeserializer = deserializer instanceof JavaBeanDeserializer ? (JavaBeanDeserializer) deserializer : null;
        int i = this.lexer.token;
        if (i != 12 && i != 16) {
            throw new JSONException("syntax error, expect {, actual " + JSONToken.name(i));
        }
        while (true) {
            String strScanSymbol = this.lexer.scanSymbol(this.symbolTable);
            if (strScanSymbol == null) {
                if (this.lexer.token == 13) {
                    this.lexer.nextToken(16);
                    return;
                } else if (this.lexer.token == 16) {
                    continue;
                }
            }
            FieldDeserializer fieldDeserializer = javaBeanDeserializer != null ? javaBeanDeserializer.getFieldDeserializer(strScanSymbol) : null;
            if (fieldDeserializer == null) {
                if ((this.lexer.features & Feature.IgnoreNotMatch.mask) == 0) {
                    throw new JSONException("setter not found, class " + cls.getName() + ", property " + strScanSymbol);
                }
                this.lexer.nextTokenWithChar(':');
                parse();
                if (this.lexer.token == 13) {
                    this.lexer.nextToken();
                    return;
                }
            } else {
                Class<?> cls2 = fieldDeserializer.fieldInfo.fieldClass;
                Type type = fieldDeserializer.fieldInfo.fieldType;
                if (cls2 == Integer.TYPE) {
                    this.lexer.nextTokenWithChar(':');
                    objDeserialze = IntegerCodec.instance.deserialze(this, type, null);
                } else if (cls2 == String.class) {
                    this.lexer.nextTokenWithChar(':');
                    objDeserialze = parseString();
                } else if (cls2 == Long.TYPE) {
                    this.lexer.nextTokenWithChar(':');
                    objDeserialze = IntegerCodec.instance.deserialze(this, type, null);
                } else {
                    ObjectDeserializer deserializer2 = this.config.getDeserializer(cls2, type);
                    this.lexer.nextTokenWithChar(':');
                    objDeserialze = deserializer2.deserialze(this, type, null);
                }
                fieldDeserializer.setValue(obj, objDeserialze);
                if (this.lexer.token != 16 && this.lexer.token == 13) {
                    this.lexer.nextToken(16);
                    return;
                }
            }
        }
    }

    public Object parseArrayWithType(Type type) {
        if (this.lexer.token == 8) {
            this.lexer.nextToken();
            return null;
        }
        Type[] actualTypeArguments = ((ParameterizedType) type).getActualTypeArguments();
        if (actualTypeArguments.length != 1) {
            throw new JSONException("not support type " + type);
        }
        Type type2 = actualTypeArguments[0];
        if (type2 instanceof Class) {
            ArrayList arrayList = new ArrayList();
            parseArray((Class<?>) type2, (Collection) arrayList);
            return arrayList;
        }
        if (type2 instanceof WildcardType) {
            WildcardType wildcardType = (WildcardType) type2;
            Type type3 = wildcardType.getUpperBounds()[0];
            if (Object.class.equals(type3)) {
                if (wildcardType.getLowerBounds().length == 0) {
                    return parse();
                }
                throw new JSONException("not support type : " + type);
            }
            ArrayList arrayList2 = new ArrayList();
            parseArray((Class<?>) type3, (Collection) arrayList2);
            return arrayList2;
        }
        if (type2 instanceof TypeVariable) {
            TypeVariable typeVariable = (TypeVariable) type2;
            Type[] bounds = typeVariable.getBounds();
            if (bounds.length != 1) {
                throw new JSONException("not support : " + typeVariable);
            }
            Type type4 = bounds[0];
            if (type4 instanceof Class) {
                ArrayList arrayList3 = new ArrayList();
                parseArray((Class<?>) type4, (Collection) arrayList3);
                return arrayList3;
            }
        }
        if (type2 instanceof ParameterizedType) {
            ArrayList arrayList4 = new ArrayList();
            parseArray((ParameterizedType) type2, arrayList4);
            return arrayList4;
        }
        throw new JSONException("TODO : " + type);
    }

    protected void checkListResolve(Collection collection) {
        if (collection instanceof List) {
            ResolveTask lastResolveTask = getLastResolveTask();
            lastResolveTask.fieldDeserializer = new ResolveFieldDeserializer(this, (List) collection, collection.size() - 1);
            lastResolveTask.ownerContext = this.contex;
            this.resolveStatus = 0;
            return;
        }
        ResolveTask lastResolveTask2 = getLastResolveTask();
        lastResolveTask2.fieldDeserializer = new ResolveFieldDeserializer(collection);
        lastResolveTask2.ownerContext = this.contex;
        this.resolveStatus = 0;
    }

    protected void checkMapResolve(Map map, Object obj) {
        ResolveFieldDeserializer resolveFieldDeserializer = new ResolveFieldDeserializer(map, obj);
        ResolveTask lastResolveTask = getLastResolveTask();
        lastResolveTask.fieldDeserializer = resolveFieldDeserializer;
        lastResolveTask.ownerContext = this.contex;
        this.resolveStatus = 0;
    }

    public Object parseObject(Map map) {
        return parseObject(map, (Object) null);
    }

    public JSONObject parseObject() {
        return (JSONObject) parseObject((this.lexer.features & Feature.OrderedField.mask) != 0 ? new JSONObject(new LinkedHashMap()) : new JSONObject(), (Object) null);
    }

    public final void parseArray(Collection collection) {
        parseArray(collection, (Object) null);
    }

    /* JADX WARN: Removed duplicated region for block: B:113:0x01fc A[Catch: all -> 0x0273, TryCatch #0 {all -> 0x0273, blocks: (B:12:0x002a, B:15:0x003e, B:20:0x004f, B:24:0x0067, B:33:0x008b, B:35:0x0091, B:37:0x009f, B:41:0x00b7, B:43:0x00c0, B:47:0x00ca, B:40:0x00af, B:49:0x00d3, B:53:0x00eb, B:55:0x00f4, B:56:0x00f7, B:52:0x00e3, B:60:0x0101, B:61:0x0106, B:63:0x010c, B:84:0x013b, B:114:0x020a, B:116:0x0211, B:117:0x0214, B:119:0x021a, B:121:0x0220, B:126:0x0235, B:129:0x0246, B:133:0x0262, B:132:0x025a, B:134:0x0265, B:86:0x0143, B:90:0x014d, B:91:0x015a, B:92:0x0162, B:93:0x0169, B:94:0x016a, B:96:0x0177, B:98:0x0187, B:97:0x0182, B:99:0x0190, B:100:0x0198, B:101:0x01a2, B:102:0x01ac, B:104:0x01c4, B:106:0x01cf, B:107:0x01d5, B:108:0x01da, B:110:0x01e7, B:112:0x01f6, B:111:0x01ef, B:113:0x01fc, B:23:0x005f, B:25:0x006e, B:27:0x0075, B:30:0x0082), top: B:142:0x002a }] */
    /* JADX WARN: Removed duplicated region for block: B:116:0x0211 A[Catch: all -> 0x0273, TryCatch #0 {all -> 0x0273, blocks: (B:12:0x002a, B:15:0x003e, B:20:0x004f, B:24:0x0067, B:33:0x008b, B:35:0x0091, B:37:0x009f, B:41:0x00b7, B:43:0x00c0, B:47:0x00ca, B:40:0x00af, B:49:0x00d3, B:53:0x00eb, B:55:0x00f4, B:56:0x00f7, B:52:0x00e3, B:60:0x0101, B:61:0x0106, B:63:0x010c, B:84:0x013b, B:114:0x020a, B:116:0x0211, B:117:0x0214, B:119:0x021a, B:121:0x0220, B:126:0x0235, B:129:0x0246, B:133:0x0262, B:132:0x025a, B:134:0x0265, B:86:0x0143, B:90:0x014d, B:91:0x015a, B:92:0x0162, B:93:0x0169, B:94:0x016a, B:96:0x0177, B:98:0x0187, B:97:0x0182, B:99:0x0190, B:100:0x0198, B:101:0x01a2, B:102:0x01ac, B:104:0x01c4, B:106:0x01cf, B:107:0x01d5, B:108:0x01da, B:110:0x01e7, B:112:0x01f6, B:111:0x01ef, B:113:0x01fc, B:23:0x005f, B:25:0x006e, B:27:0x0075, B:30:0x0082), top: B:142:0x002a }] */
    /* JADX WARN: Removed duplicated region for block: B:119:0x021a A[Catch: all -> 0x0273, TryCatch #0 {all -> 0x0273, blocks: (B:12:0x002a, B:15:0x003e, B:20:0x004f, B:24:0x0067, B:33:0x008b, B:35:0x0091, B:37:0x009f, B:41:0x00b7, B:43:0x00c0, B:47:0x00ca, B:40:0x00af, B:49:0x00d3, B:53:0x00eb, B:55:0x00f4, B:56:0x00f7, B:52:0x00e3, B:60:0x0101, B:61:0x0106, B:63:0x010c, B:84:0x013b, B:114:0x020a, B:116:0x0211, B:117:0x0214, B:119:0x021a, B:121:0x0220, B:126:0x0235, B:129:0x0246, B:133:0x0262, B:132:0x025a, B:134:0x0265, B:86:0x0143, B:90:0x014d, B:91:0x015a, B:92:0x0162, B:93:0x0169, B:94:0x016a, B:96:0x0177, B:98:0x0187, B:97:0x0182, B:99:0x0190, B:100:0x0198, B:101:0x01a2, B:102:0x01ac, B:104:0x01c4, B:106:0x01cf, B:107:0x01d5, B:108:0x01da, B:110:0x01e7, B:112:0x01f6, B:111:0x01ef, B:113:0x01fc, B:23:0x005f, B:25:0x006e, B:27:0x0075, B:30:0x0082), top: B:142:0x002a }] */
    /* JADX WARN: Removed duplicated region for block: B:46:0x00c6 A[PHI: r5
      0x00c6: PHI (r5v11 boolean) = (r5v9 boolean), (r5v9 boolean), (r5v9 boolean), (r5v8 boolean) binds: [B:118:0x0218, B:126:0x0235, B:121:0x0220, B:45:0x00c5] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:61:0x0106 A[Catch: all -> 0x0273, PHI: r5
      0x0106: PHI (r5v9 boolean) = (r5v8 boolean), (r5v8 boolean), (r5v8 boolean), (r5v14 boolean) binds: [B:32:0x0089, B:34:0x008f, B:60:0x0101, B:47:0x00ca] A[DONT_GENERATE, DONT_INLINE], TryCatch #0 {all -> 0x0273, blocks: (B:12:0x002a, B:15:0x003e, B:20:0x004f, B:24:0x0067, B:33:0x008b, B:35:0x0091, B:37:0x009f, B:41:0x00b7, B:43:0x00c0, B:47:0x00ca, B:40:0x00af, B:49:0x00d3, B:53:0x00eb, B:55:0x00f4, B:56:0x00f7, B:52:0x00e3, B:60:0x0101, B:61:0x0106, B:63:0x010c, B:84:0x013b, B:114:0x020a, B:116:0x0211, B:117:0x0214, B:119:0x021a, B:121:0x0220, B:126:0x0235, B:129:0x0246, B:133:0x0262, B:132:0x025a, B:134:0x0265, B:86:0x0143, B:90:0x014d, B:91:0x015a, B:92:0x0162, B:93:0x0169, B:94:0x016a, B:96:0x0177, B:98:0x0187, B:97:0x0182, B:99:0x0190, B:100:0x0198, B:101:0x01a2, B:102:0x01ac, B:104:0x01c4, B:106:0x01cf, B:107:0x01d5, B:108:0x01da, B:110:0x01e7, B:112:0x01f6, B:111:0x01ef, B:113:0x01fc, B:23:0x005f, B:25:0x006e, B:27:0x0075, B:30:0x0082), top: B:142:0x002a }] */
    /* JADX WARN: Removed duplicated region for block: B:63:0x010c A[Catch: all -> 0x0273, LOOP:1: B:62:0x010a->B:63:0x010c, LOOP_END, TryCatch #0 {all -> 0x0273, blocks: (B:12:0x002a, B:15:0x003e, B:20:0x004f, B:24:0x0067, B:33:0x008b, B:35:0x0091, B:37:0x009f, B:41:0x00b7, B:43:0x00c0, B:47:0x00ca, B:40:0x00af, B:49:0x00d3, B:53:0x00eb, B:55:0x00f4, B:56:0x00f7, B:52:0x00e3, B:60:0x0101, B:61:0x0106, B:63:0x010c, B:84:0x013b, B:114:0x020a, B:116:0x0211, B:117:0x0214, B:119:0x021a, B:121:0x0220, B:126:0x0235, B:129:0x0246, B:133:0x0262, B:132:0x025a, B:134:0x0265, B:86:0x0143, B:90:0x014d, B:91:0x015a, B:92:0x0162, B:93:0x0169, B:94:0x016a, B:96:0x0177, B:98:0x0187, B:97:0x0182, B:99:0x0190, B:100:0x0198, B:101:0x01a2, B:102:0x01ac, B:104:0x01c4, B:106:0x01cf, B:107:0x01d5, B:108:0x01da, B:110:0x01e7, B:112:0x01f6, B:111:0x01ef, B:113:0x01fc, B:23:0x005f, B:25:0x006e, B:27:0x0075, B:30:0x0082), top: B:142:0x002a }] */
    /* JADX WARN: Removed duplicated region for block: B:66:0x011a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final void parseArray(java.util.Collection r17, java.lang.Object r18) {
        /*
            Method dump skipped, instructions count: 676
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alibaba.fastjson.parser.DefaultJSONParser.parseArray(java.util.Collection, java.lang.Object):void");
    }

    protected void addResolveTask(ResolveTask resolveTask) {
        if (this.resolveTaskList == null) {
            this.resolveTaskList = new ArrayList(2);
        }
        this.resolveTaskList.add(resolveTask);
    }

    protected ResolveTask getLastResolveTask() {
        return this.resolveTaskList.get(r0.size() - 1);
    }

    public List<ExtraProcessor> getExtraProcessors() {
        if (this.extraProcessors == null) {
            this.extraProcessors = new ArrayList(2);
        }
        return this.extraProcessors;
    }

    public List<ExtraTypeProvider> getExtraTypeProviders() {
        if (this.extraTypeProviders == null) {
            this.extraTypeProviders = new ArrayList(2);
        }
        return this.extraTypeProviders;
    }

    public void setContext(ParseContext parseContext) {
        if (this.lexer.disableCircularReferenceDetect) {
            return;
        }
        this.contex = parseContext;
    }

    protected void popContext() {
        this.contex = this.contex.parent;
        ParseContext[] parseContextArr = this.contextArray;
        int i = this.contextArrayIndex;
        parseContextArr[i - 1] = null;
        this.contextArrayIndex = i - 1;
    }

    protected ParseContext setContext(ParseContext parseContext, Object obj, Object obj2) {
        if (this.lexer.disableCircularReferenceDetect) {
            return null;
        }
        this.contex = new ParseContext(parseContext, obj, obj2);
        int i = this.contextArrayIndex;
        this.contextArrayIndex = i + 1;
        ParseContext[] parseContextArr = this.contextArray;
        if (parseContextArr == null) {
            this.contextArray = new ParseContext[8];
        } else if (i >= parseContextArr.length) {
            ParseContext[] parseContextArr2 = new ParseContext[(parseContextArr.length * 3) / 2];
            System.arraycopy(parseContextArr, 0, parseContextArr2, 0, parseContextArr.length);
            this.contextArray = parseContextArr2;
        }
        ParseContext[] parseContextArr3 = this.contextArray;
        ParseContext parseContext2 = this.contex;
        parseContextArr3[i] = parseContext2;
        return parseContext2;
    }

    public Object parse() {
        return parse(null);
    }

    public Object parse(Object obj) {
        int i = this.lexer.token;
        if (i == 2) {
            Number numberIntegerValue = this.lexer.integerValue();
            this.lexer.nextToken();
            return numberIntegerValue;
        }
        if (i == 3) {
            Number numberDecimalValue = this.lexer.decimalValue((this.lexer.features & Feature.UseBigDecimal.mask) != 0);
            this.lexer.nextToken();
            return numberDecimalValue;
        }
        if (i == 4) {
            String strStringVal = this.lexer.stringVal();
            this.lexer.nextToken(16);
            if ((this.lexer.features & Feature.AllowISO8601DateFormat.mask) != 0) {
                JSONLexer jSONLexer = new JSONLexer(strStringVal);
                try {
                    if (jSONLexer.scanISO8601DateIfMatch(true)) {
                        return jSONLexer.calendar.getTime();
                    }
                } finally {
                    jSONLexer.close();
                }
            }
            return strStringVal;
        }
        if (i == 12) {
            return parseObject((this.lexer.features & Feature.OrderedField.mask) != 0 ? new JSONObject(new LinkedHashMap()) : new JSONObject(), obj);
        }
        if (i == 14) {
            JSONArray jSONArray = new JSONArray();
            parseArray(jSONArray, obj);
            return jSONArray;
        }
        switch (i) {
            case 6:
                this.lexer.nextToken(16);
                return Boolean.TRUE;
            case 7:
                this.lexer.nextToken(16);
                return Boolean.FALSE;
            case 8:
                break;
            case 9:
                this.lexer.nextToken(18);
                if (this.lexer.token != 18) {
                    throw new JSONException("syntax error, " + this.lexer.info());
                }
                this.lexer.nextToken(10);
                accept(10);
                long jLongValue = this.lexer.integerValue().longValue();
                accept(2);
                accept(11);
                return new Date(jLongValue);
            default:
                switch (i) {
                    case 20:
                        if (this.lexer.isBlankInput()) {
                            return null;
                        }
                        throw new JSONException("syntax error, " + this.lexer.info());
                    case 21:
                        this.lexer.nextToken();
                        HashSet hashSet = new HashSet();
                        parseArray(hashSet, obj);
                        return hashSet;
                    case 22:
                        this.lexer.nextToken();
                        TreeSet treeSet = new TreeSet();
                        parseArray(treeSet, obj);
                        return treeSet;
                    case 23:
                        break;
                    default:
                        throw new JSONException("syntax error, " + this.lexer.info());
                }
        }
        this.lexer.nextToken();
        return null;
    }

    public void config(Feature feature, boolean z) {
        this.lexer.config(feature, z);
    }

    public final void accept(int i) {
        if (this.lexer.token == i) {
            this.lexer.nextToken();
            return;
        }
        throw new JSONException("syntax error, expect " + JSONToken.name(i) + ", actual " + JSONToken.name(this.lexer.token));
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() {
        try {
            if (this.lexer.token == 20) {
            } else {
                throw new JSONException("not close json text, token : " + JSONToken.name(this.lexer.token));
            }
        } finally {
            this.lexer.close();
        }
    }

    public void handleResovleTask(Object obj) {
        List<ResolveTask> list = this.resolveTaskList;
        if (list == null) {
            return;
        }
        int size = list.size();
        for (int i = 0; i < size; i++) {
            ResolveTask resolveTask = this.resolveTaskList.get(i);
            FieldDeserializer fieldDeserializer = resolveTask.fieldDeserializer;
            if (fieldDeserializer != null) {
                Object obj2 = null;
                Object obj3 = resolveTask.ownerContext != null ? resolveTask.ownerContext.object : null;
                String str = resolveTask.referenceValue;
                if (str.startsWith("$")) {
                    for (int i2 = 0; i2 < this.contextArrayIndex; i2++) {
                        if (str.equals(this.contextArray[i2].toString())) {
                            obj2 = this.contextArray[i2].object;
                        }
                    }
                } else {
                    obj2 = resolveTask.context.object;
                }
                fieldDeserializer.setValue(obj3, obj2);
            }
        }
    }

    public String parseString() {
        int i = this.lexer.token;
        if (i != 4) {
            if (i == 2) {
                String strNumberString = this.lexer.numberString();
                this.lexer.nextToken(16);
                return strNumberString;
            }
            Object obj = parse();
            if (obj == null) {
                return null;
            }
            return obj.toString();
        }
        String strStringVal = this.lexer.stringVal();
        char c = this.lexer.ch;
        char cCharAt = JSONLexer.EOI;
        if (c == ',') {
            JSONLexer jSONLexer = this.lexer;
            int i2 = jSONLexer.bp + 1;
            jSONLexer.bp = i2;
            JSONLexer jSONLexer2 = this.lexer;
            if (i2 < jSONLexer2.len) {
                cCharAt = this.lexer.text.charAt(i2);
            }
            jSONLexer2.ch = cCharAt;
            this.lexer.token = 16;
        } else if (this.lexer.ch == ']') {
            JSONLexer jSONLexer3 = this.lexer;
            int i3 = jSONLexer3.bp + 1;
            jSONLexer3.bp = i3;
            JSONLexer jSONLexer4 = this.lexer;
            if (i3 < jSONLexer4.len) {
                cCharAt = this.lexer.text.charAt(i3);
            }
            jSONLexer4.ch = cCharAt;
            this.lexer.token = 15;
        } else if (this.lexer.ch == '}') {
            JSONLexer jSONLexer5 = this.lexer;
            int i4 = jSONLexer5.bp + 1;
            jSONLexer5.bp = i4;
            JSONLexer jSONLexer6 = this.lexer;
            if (i4 < jSONLexer6.len) {
                cCharAt = this.lexer.text.charAt(i4);
            }
            jSONLexer6.ch = cCharAt;
            this.lexer.token = 13;
        } else {
            this.lexer.nextToken();
        }
        return strStringVal;
    }

    public static class ResolveTask {
        private final ParseContext context;
        public FieldDeserializer fieldDeserializer;
        public ParseContext ownerContext;
        private final String referenceValue;

        public ResolveTask(ParseContext parseContext, String str) {
            this.context = parseContext;
            this.referenceValue = str;
        }
    }
}
