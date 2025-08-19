package com.alibaba.fastjson.parser;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.deserializer.ExtraProcessable;
import com.alibaba.fastjson.parser.deserializer.ExtraProcessor;
import com.alibaba.fastjson.parser.deserializer.ExtraTypeProvider;
import com.alibaba.fastjson.parser.deserializer.FieldDeserializer;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.alibaba.fastjson.util.FieldInfo;
import com.alibaba.fastjson.util.TypeUtils;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import kotlin.text.Typography;

/* loaded from: classes.dex */
public class JavaBeanDeserializer implements ObjectDeserializer {
    public final JavaBeanInfo beanInfo;
    private final Class<?> clazz;
    private ConcurrentMap<String, Object> extraFieldDeserializers;
    private final FieldDeserializer[] fieldDeserializers;
    private final FieldDeserializer[] sortedFieldDeserializers;

    public JavaBeanDeserializer(ParserConfig parserConfig, Class<?> cls, Type type) {
        this(parserConfig, cls, type, JavaBeanInfo.build(cls, cls.getModifiers(), type, false, true, true, true, parserConfig.propertyNamingStrategy));
    }

    public JavaBeanDeserializer(ParserConfig parserConfig, Class<?> cls, Type type, JavaBeanInfo javaBeanInfo) {
        this.clazz = cls;
        this.beanInfo = javaBeanInfo;
        this.sortedFieldDeserializers = new FieldDeserializer[javaBeanInfo.sortedFields.length];
        int length = javaBeanInfo.sortedFields.length;
        for (int i = 0; i < length; i++) {
            this.sortedFieldDeserializers[i] = parserConfig.createFieldDeserializer(parserConfig, cls, javaBeanInfo.sortedFields[i]);
        }
        this.fieldDeserializers = new FieldDeserializer[javaBeanInfo.fields.length];
        int length2 = javaBeanInfo.fields.length;
        for (int i2 = 0; i2 < length2; i2++) {
            this.fieldDeserializers[i2] = getFieldDeserializer(javaBeanInfo.fields[i2].name);
        }
    }

    protected Object createInstance(DefaultJSONParser defaultJSONParser, Type type) throws IllegalAccessException, InstantiationException, IllegalArgumentException, InvocationTargetException {
        Object objNewInstance;
        if ((type instanceof Class) && this.clazz.isInterface()) {
            return Proxy.newProxyInstance(Thread.currentThread().getContextClassLoader(), new Class[]{(Class) type}, new JSONObject((defaultJSONParser.lexer.features & Feature.OrderedField.mask) != 0));
        }
        if (this.beanInfo.defaultConstructor == null && this.beanInfo.factoryMethod == null) {
            return null;
        }
        if (this.beanInfo.factoryMethod != null && this.beanInfo.defaultConstructorParameterSize > 0) {
            return null;
        }
        try {
            Constructor<?> constructor = this.beanInfo.defaultConstructor;
            if (this.beanInfo.defaultConstructorParameterSize != 0) {
                objNewInstance = constructor.newInstance(defaultJSONParser.contex.object);
            } else if (constructor != null) {
                objNewInstance = constructor.newInstance(new Object[0]);
            } else {
                objNewInstance = this.beanInfo.factoryMethod.invoke(null, new Object[0]);
            }
            if (defaultJSONParser != null && (defaultJSONParser.lexer.features & Feature.InitStringFieldAsEmpty.mask) != 0) {
                for (FieldInfo fieldInfo : this.beanInfo.fields) {
                    if (fieldInfo.fieldClass == String.class) {
                        fieldInfo.set(objNewInstance, "");
                    }
                }
            }
            return objNewInstance;
        } catch (Exception e) {
            throw new JSONException("create instance error, class " + this.clazz.getName(), e);
        }
    }

    @Override // com.alibaba.fastjson.parser.deserializer.ObjectDeserializer
    public <T> T deserialze(DefaultJSONParser defaultJSONParser, Type type, Object obj) {
        return (T) deserialze(defaultJSONParser, type, obj, null);
    }

    private <T> T deserialzeArrayMapping(DefaultJSONParser defaultJSONParser, Type type, Object obj, Object obj2) throws IllegalAccessException, IllegalArgumentException {
        Enum enumValueOf;
        String strScanStringValue;
        JSONLexer jSONLexer = defaultJSONParser.lexer;
        T t = (T) createInstance(defaultJSONParser, type);
        int length = this.sortedFieldDeserializers.length;
        int i = 0;
        while (i < length) {
            char c = i == length + (-1) ? ']' : ',';
            FieldDeserializer fieldDeserializer = this.sortedFieldDeserializers[i];
            FieldInfo fieldInfo = fieldDeserializer.fieldInfo;
            Class<?> cls = fieldInfo.fieldClass;
            try {
                if (cls == Integer.TYPE) {
                    int iScanLongValue = (int) jSONLexer.scanLongValue();
                    if (fieldInfo.fieldAccess) {
                        fieldInfo.field.setInt(t, iScanLongValue);
                    } else {
                        fieldDeserializer.setValue(t, new Integer(iScanLongValue));
                    }
                    if (jSONLexer.ch == ',') {
                        int i2 = jSONLexer.bp + 1;
                        jSONLexer.bp = i2;
                        jSONLexer.ch = i2 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i2);
                        jSONLexer.token = 16;
                    } else if (jSONLexer.ch == ']') {
                        int i3 = jSONLexer.bp + 1;
                        jSONLexer.bp = i3;
                        jSONLexer.ch = i3 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i3);
                        jSONLexer.token = 15;
                    } else {
                        jSONLexer.nextToken();
                    }
                } else if (cls == String.class) {
                    if (jSONLexer.ch == '\"') {
                        strScanStringValue = jSONLexer.scanStringValue(Typography.quote);
                    } else if (jSONLexer.ch == 'n' && jSONLexer.text.startsWith("null", jSONLexer.bp)) {
                        jSONLexer.bp += 4;
                        jSONLexer.ch = jSONLexer.bp >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(jSONLexer.bp);
                        strScanStringValue = null;
                    } else {
                        throw new JSONException("not match string. feild : " + obj);
                    }
                    if (fieldInfo.fieldAccess) {
                        fieldInfo.field.set(t, strScanStringValue);
                    } else {
                        fieldDeserializer.setValue(t, strScanStringValue);
                    }
                    if (jSONLexer.ch == ',') {
                        int i4 = jSONLexer.bp + 1;
                        jSONLexer.bp = i4;
                        jSONLexer.ch = i4 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i4);
                        jSONLexer.token = 16;
                    } else if (jSONLexer.ch == ']') {
                        int i5 = jSONLexer.bp + 1;
                        jSONLexer.bp = i5;
                        jSONLexer.ch = i5 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i5);
                        jSONLexer.token = 15;
                    } else {
                        jSONLexer.nextToken();
                    }
                } else {
                    if (cls == Long.TYPE) {
                        long jScanLongValue = jSONLexer.scanLongValue();
                        if (fieldInfo.fieldAccess) {
                            fieldInfo.field.setLong(t, jScanLongValue);
                        } else {
                            fieldDeserializer.setValue(t, new Long(jScanLongValue));
                        }
                        if (jSONLexer.ch == ',') {
                            int i6 = jSONLexer.bp + 1;
                            jSONLexer.bp = i6;
                            jSONLexer.ch = i6 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i6);
                            jSONLexer.token = 16;
                        } else if (jSONLexer.ch == ']') {
                            int i7 = jSONLexer.bp + 1;
                            jSONLexer.bp = i7;
                            jSONLexer.ch = i7 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i7);
                            jSONLexer.token = 15;
                        } else {
                            jSONLexer.nextToken();
                        }
                    } else if (cls == Boolean.TYPE) {
                        boolean zScanBoolean = jSONLexer.scanBoolean();
                        if (fieldInfo.fieldAccess) {
                            fieldInfo.field.setBoolean(t, zScanBoolean);
                        } else {
                            fieldDeserializer.setValue(t, Boolean.valueOf(zScanBoolean));
                        }
                        if (jSONLexer.ch == ',') {
                            int i8 = jSONLexer.bp + 1;
                            jSONLexer.bp = i8;
                            jSONLexer.ch = i8 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i8);
                            jSONLexer.token = 16;
                        } else if (jSONLexer.ch == ']') {
                            int i9 = jSONLexer.bp + 1;
                            jSONLexer.bp = i9;
                            jSONLexer.ch = i9 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i9);
                            jSONLexer.token = 15;
                        } else {
                            jSONLexer.nextToken();
                        }
                    } else if (cls.isEnum()) {
                        char c2 = jSONLexer.ch;
                        if (c2 == '\"') {
                            String strScanSymbol = jSONLexer.scanSymbol(defaultJSONParser.symbolTable);
                            enumValueOf = strScanSymbol == null ? null : Enum.valueOf(cls, strScanSymbol);
                        } else if (c2 >= '0' && c2 <= '9') {
                            enumValueOf = ((EnumDeserializer) ((DefaultFieldDeserializer) fieldDeserializer).getFieldValueDeserilizer(defaultJSONParser.config)).values[(int) jSONLexer.scanLongValue()];
                        } else {
                            throw new JSONException("illegal enum." + jSONLexer.info());
                        }
                        fieldDeserializer.setValue(t, enumValueOf);
                        if (jSONLexer.ch == ',') {
                            int i10 = jSONLexer.bp + 1;
                            jSONLexer.bp = i10;
                            jSONLexer.ch = i10 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i10);
                            jSONLexer.token = 16;
                        } else if (jSONLexer.ch == ']') {
                            int i11 = jSONLexer.bp + 1;
                            jSONLexer.bp = i11;
                            jSONLexer.ch = i11 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i11);
                            jSONLexer.token = 15;
                        } else {
                            jSONLexer.nextToken();
                        }
                    } else if (cls == Date.class && jSONLexer.ch == '1') {
                        fieldDeserializer.setValue(t, new Date(jSONLexer.scanLongValue()));
                        if (jSONLexer.ch == ',') {
                            int i12 = jSONLexer.bp + 1;
                            jSONLexer.bp = i12;
                            jSONLexer.ch = i12 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i12);
                            jSONLexer.token = 16;
                        } else if (jSONLexer.ch == ']') {
                            int i13 = jSONLexer.bp + 1;
                            jSONLexer.bp = i13;
                            jSONLexer.ch = i13 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i13);
                            jSONLexer.token = 15;
                        } else {
                            jSONLexer.nextToken();
                        }
                    } else {
                        if (jSONLexer.ch == '[') {
                            int i14 = jSONLexer.bp + 1;
                            jSONLexer.bp = i14;
                            jSONLexer.ch = i14 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i14);
                            jSONLexer.token = 14;
                        } else if (jSONLexer.ch == '{') {
                            int i15 = jSONLexer.bp + 1;
                            jSONLexer.bp = i15;
                            jSONLexer.ch = i15 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i15);
                            jSONLexer.token = 12;
                        } else {
                            jSONLexer.nextToken();
                        }
                        fieldDeserializer.parseField(defaultJSONParser, t, fieldInfo.fieldType, null);
                        if (c == ']') {
                            if (jSONLexer.token != 15) {
                                throw new JSONException("syntax error");
                            }
                        } else if (c == ',' && jSONLexer.token != 16) {
                            throw new JSONException("syntax error");
                        }
                    }
                    i++;
                }
                i++;
            } catch (IllegalAccessException e) {
                throw new JSONException("set " + fieldInfo.name + "error", e);
            }
        }
        if (jSONLexer.ch == ',') {
            int i16 = jSONLexer.bp + 1;
            jSONLexer.bp = i16;
            jSONLexer.ch = i16 >= jSONLexer.len ? JSONLexer.EOI : jSONLexer.text.charAt(i16);
            jSONLexer.token = 16;
        } else {
            jSONLexer.nextToken();
        }
        return t;
    }

    /* JADX WARN: Code restructure failed: missing block: B:270:0x03ca, code lost:
    
        r11 = (T) r1;
        r1 = r20;
        r19 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:273:0x03de, code lost:
    
        r3 = getSeeAlso(r37.config, r36.beanInfo, r2);
     */
    /* JADX WARN: Code restructure failed: missing block: B:274:0x03e6, code lost:
    
        if (r3 != null) goto L284;
     */
    /* JADX WARN: Code restructure failed: missing block: B:275:0x03e8, code lost:
    
        r12 = com.alibaba.fastjson.util.TypeUtils.loadClass(r2, r37.config.defaultClassLoader);
        r0 = com.alibaba.fastjson.util.TypeUtils.getClass(r38);
     */
    /* JADX WARN: Code restructure failed: missing block: B:276:0x03f4, code lost:
    
        if (r0 == null) goto L283;
     */
    /* JADX WARN: Code restructure failed: missing block: B:277:0x03f6, code lost:
    
        if (r12 == null) goto L281;
     */
    /* JADX WARN: Code restructure failed: missing block: B:279:0x03fc, code lost:
    
        if (r0.isAssignableFrom(r12) == false) goto L281;
     */
    /* JADX WARN: Code restructure failed: missing block: B:282:0x0406, code lost:
    
        throw new com.alibaba.fastjson.JSONException("type not match");
     */
    /* JADX WARN: Code restructure failed: missing block: B:283:0x0407, code lost:
    
        r3 = r37.config.getDeserializer(r12);
     */
    /* JADX WARN: Code restructure failed: missing block: B:284:0x040e, code lost:
    
        r12 = null;
     */
    /* JADX WARN: Code restructure failed: missing block: B:285:0x040f, code lost:
    
        r0 = (T) r3.deserialze(r37, r12, r39);
     */
    /* JADX WARN: Code restructure failed: missing block: B:286:0x0413, code lost:
    
        if (r6 == null) goto L288;
     */
    /* JADX WARN: Code restructure failed: missing block: B:287:0x0415, code lost:
    
        r6.object = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:288:0x0417, code lost:
    
        r37.setContext(r14);
     */
    /* JADX WARN: Code restructure failed: missing block: B:289:0x041a, code lost:
    
        return r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:402:0x059c, code lost:
    
        r6 = r12;
        r1 = r20;
     */
    /* JADX WARN: Code restructure failed: missing block: B:403:0x059f, code lost:
    
        if (r11 != null) goto L455;
     */
    /* JADX WARN: Code restructure failed: missing block: B:404:0x05a1, code lost:
    
        if (r1 != null) goto L412;
     */
    /* JADX WARN: Code restructure failed: missing block: B:405:0x05a3, code lost:
    
        r1 = (T) createInstance(r37, r38);
     */
    /* JADX WARN: Code restructure failed: missing block: B:406:0x05a7, code lost:
    
        if (r6 != null) goto L408;
     */
    /* JADX WARN: Code restructure failed: missing block: B:407:0x05a9, code lost:
    
        r6 = r37.setContext(r14, r1, r39);
     */
    /* JADX WARN: Code restructure failed: missing block: B:408:0x05ad, code lost:
    
        if (r6 == null) goto L410;
     */
    /* JADX WARN: Code restructure failed: missing block: B:409:0x05af, code lost:
    
        r6.object = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:410:0x05b1, code lost:
    
        r37.setContext(r14);
     */
    /* JADX WARN: Code restructure failed: missing block: B:411:0x05b4, code lost:
    
        return r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:412:0x05b5, code lost:
    
        r0 = r36.fieldDeserializers.length;
        r2 = new java.lang.Object[r0];
        r3 = r19;
     */
    /* JADX WARN: Code restructure failed: missing block: B:413:0x05bc, code lost:
    
        if (r3 >= r0) goto L523;
     */
    /* JADX WARN: Code restructure failed: missing block: B:414:0x05be, code lost:
    
        r4 = r36.fieldDeserializers[r3].fieldInfo;
        r2[r3] = r1.get(r4.name);
        r5 = r1.get(r4.name);
     */
    /* JADX WARN: Code restructure failed: missing block: B:415:0x05d2, code lost:
    
        if (r5 != null) goto L525;
     */
    /* JADX WARN: Code restructure failed: missing block: B:416:0x05d4, code lost:
    
        r4 = r4.fieldType;
     */
    /* JADX WARN: Code restructure failed: missing block: B:417:0x05d8, code lost:
    
        if (r4 != java.lang.Byte.TYPE) goto L419;
     */
    /* JADX WARN: Code restructure failed: missing block: B:418:0x05da, code lost:
    
        r5 = java.lang.Byte.valueOf(r19);
     */
    /* JADX WARN: Code restructure failed: missing block: B:420:0x05e1, code lost:
    
        if (r4 != java.lang.Short.TYPE) goto L422;
     */
    /* JADX WARN: Code restructure failed: missing block: B:421:0x05e3, code lost:
    
        r5 = java.lang.Short.valueOf(r19);
     */
    /* JADX WARN: Code restructure failed: missing block: B:423:0x05ea, code lost:
    
        if (r4 != java.lang.Integer.TYPE) goto L425;
     */
    /* JADX WARN: Code restructure failed: missing block: B:424:0x05ec, code lost:
    
        r5 = java.lang.Integer.valueOf(r19);
     */
    /* JADX WARN: Code restructure failed: missing block: B:426:0x05f3, code lost:
    
        if (r4 != java.lang.Long.TYPE) goto L428;
     */
    /* JADX WARN: Code restructure failed: missing block: B:427:0x05f5, code lost:
    
        r5 = 0L;
     */
    /* JADX WARN: Code restructure failed: missing block: B:429:0x05fc, code lost:
    
        if (r4 != java.lang.Float.TYPE) goto L431;
     */
    /* JADX WARN: Code restructure failed: missing block: B:430:0x05fe, code lost:
    
        r5 = java.lang.Float.valueOf(0.0f);
     */
    /* JADX WARN: Code restructure failed: missing block: B:432:0x0605, code lost:
    
        if (r4 != java.lang.Double.TYPE) goto L434;
     */
    /* JADX WARN: Code restructure failed: missing block: B:433:0x0607, code lost:
    
        r5 = java.lang.Double.valueOf(0.0d);
     */
    /* JADX WARN: Code restructure failed: missing block: B:435:0x060e, code lost:
    
        if (r4 != java.lang.Boolean.TYPE) goto L437;
     */
    /* JADX WARN: Code restructure failed: missing block: B:436:0x0610, code lost:
    
        r5 = java.lang.Boolean.FALSE;
     */
    /* JADX WARN: Code restructure failed: missing block: B:437:0x0612, code lost:
    
        r2[r3] = r5;
     */
    /* JADX WARN: Code restructure failed: missing block: B:438:0x0614, code lost:
    
        r3 = r3 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:440:0x061b, code lost:
    
        if (r36.beanInfo.creatorConstructor == null) goto L446;
     */
    /* JADX WARN: Code restructure failed: missing block: B:441:0x061d, code lost:
    
        r11 = (T) r36.beanInfo.creatorConstructor.newInstance(r2);
     */
    /* JADX WARN: Code restructure failed: missing block: B:443:0x0626, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:445:0x0647, code lost:
    
        throw new com.alibaba.fastjson.JSONException("create instance error, " + r36.beanInfo.creatorConstructor.toGenericString(), r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:447:0x064c, code lost:
    
        if (r36.beanInfo.factoryMethod == null) goto L455;
     */
    /* JADX WARN: Code restructure failed: missing block: B:448:0x064e, code lost:
    
        r11 = (T) r36.beanInfo.factoryMethod.invoke(null, r2);
     */
    /* JADX WARN: Code restructure failed: missing block: B:450:0x0658, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:452:0x0679, code lost:
    
        throw new com.alibaba.fastjson.JSONException("create factory method error, " + r36.beanInfo.factoryMethod.toString(), r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:453:0x067a, code lost:
    
        r0 = th;
     */
    /* JADX WARN: Code restructure failed: missing block: B:454:0x067b, code lost:
    
        r12 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:455:0x067d, code lost:
    
        if (r6 == null) goto L457;
     */
    /* JADX WARN: Code restructure failed: missing block: B:456:0x067f, code lost:
    
        r6.object = r11;
     */
    /* JADX WARN: Code restructure failed: missing block: B:457:0x0681, code lost:
    
        r37.setContext(r14);
     */
    /* JADX WARN: Code restructure failed: missing block: B:458:0x0684, code lost:
    
        return (T) r11;
     */
    /* JADX WARN: Removed duplicated region for block: B:215:0x02cf A[Catch: all -> 0x00df, TryCatch #7 {all -> 0x00df, blocks: (B:65:0x00cf, B:67:0x00d5, B:75:0x00ec, B:76:0x00f4, B:79:0x0101, B:84:0x0110, B:91:0x011e, B:215:0x02cf, B:217:0x02d9, B:219:0x02e3, B:407:0x05a9, B:226:0x02fa, B:228:0x0302, B:230:0x030e, B:248:0x035d, B:250:0x0366, B:255:0x0376, B:256:0x037d, B:231:0x0312, B:233:0x031a, B:235:0x0320, B:236:0x0323, B:237:0x032f, B:240:0x0338, B:242:0x033c, B:243:0x033f, B:245:0x0343, B:246:0x0346, B:247:0x0352, B:257:0x037e, B:258:0x039a, B:261:0x039f, B:263:0x03a7, B:265:0x03b4, B:267:0x03c1, B:269:0x03c7, B:273:0x03de, B:275:0x03e8, B:278:0x03f8, B:281:0x03ff, B:282:0x0406, B:283:0x0407, B:285:0x040f, B:290:0x041b, B:291:0x0422, B:295:0x042e, B:297:0x0434, B:299:0x0440, B:94:0x0134, B:96:0x0138, B:98:0x014a, B:103:0x0154, B:108:0x015e, B:113:0x0168, B:115:0x016c, B:117:0x0176, B:119:0x017e, B:120:0x0185, B:122:0x0189, B:127:0x01a4, B:130:0x01ae, B:132:0x01b2, B:135:0x01ba, B:138:0x01c4, B:140:0x01c8, B:143:0x01d0, B:146:0x01da, B:148:0x01de, B:151:0x01e6, B:154:0x01f0, B:156:0x01f4, B:159:0x01fc, B:162:0x0206, B:164:0x020a, B:165:0x020e, B:168:0x0222, B:171:0x0230, B:173:0x0234, B:175:0x023f, B:178:0x024f, B:180:0x0253, B:182:0x025f, B:185:0x026d, B:187:0x0271, B:188:0x0274, B:193:0x0286, B:195:0x028a, B:197:0x0292, B:202:0x02a9, B:204:0x02ad), top: B:490:0x00cf }] */
    /* JADX WARN: Removed duplicated region for block: B:294:0x042c A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:297:0x0434 A[Catch: all -> 0x00df, TryCatch #7 {all -> 0x00df, blocks: (B:65:0x00cf, B:67:0x00d5, B:75:0x00ec, B:76:0x00f4, B:79:0x0101, B:84:0x0110, B:91:0x011e, B:215:0x02cf, B:217:0x02d9, B:219:0x02e3, B:407:0x05a9, B:226:0x02fa, B:228:0x0302, B:230:0x030e, B:248:0x035d, B:250:0x0366, B:255:0x0376, B:256:0x037d, B:231:0x0312, B:233:0x031a, B:235:0x0320, B:236:0x0323, B:237:0x032f, B:240:0x0338, B:242:0x033c, B:243:0x033f, B:245:0x0343, B:246:0x0346, B:247:0x0352, B:257:0x037e, B:258:0x039a, B:261:0x039f, B:263:0x03a7, B:265:0x03b4, B:267:0x03c1, B:269:0x03c7, B:273:0x03de, B:275:0x03e8, B:278:0x03f8, B:281:0x03ff, B:282:0x0406, B:283:0x0407, B:285:0x040f, B:290:0x041b, B:291:0x0422, B:295:0x042e, B:297:0x0434, B:299:0x0440, B:94:0x0134, B:96:0x0138, B:98:0x014a, B:103:0x0154, B:108:0x015e, B:113:0x0168, B:115:0x016c, B:117:0x0176, B:119:0x017e, B:120:0x0185, B:122:0x0189, B:127:0x01a4, B:130:0x01ae, B:132:0x01b2, B:135:0x01ba, B:138:0x01c4, B:140:0x01c8, B:143:0x01d0, B:146:0x01da, B:148:0x01de, B:151:0x01e6, B:154:0x01f0, B:156:0x01f4, B:159:0x01fc, B:162:0x0206, B:164:0x020a, B:165:0x020e, B:168:0x0222, B:171:0x0230, B:173:0x0234, B:175:0x023f, B:178:0x024f, B:180:0x0253, B:182:0x025f, B:185:0x026d, B:187:0x0271, B:188:0x0274, B:193:0x0286, B:195:0x028a, B:197:0x0292, B:202:0x02a9, B:204:0x02ad), top: B:490:0x00cf }] */
    /* JADX WARN: Removed duplicated region for block: B:299:0x0440 A[Catch: all -> 0x00df, TRY_LEAVE, TryCatch #7 {all -> 0x00df, blocks: (B:65:0x00cf, B:67:0x00d5, B:75:0x00ec, B:76:0x00f4, B:79:0x0101, B:84:0x0110, B:91:0x011e, B:215:0x02cf, B:217:0x02d9, B:219:0x02e3, B:407:0x05a9, B:226:0x02fa, B:228:0x0302, B:230:0x030e, B:248:0x035d, B:250:0x0366, B:255:0x0376, B:256:0x037d, B:231:0x0312, B:233:0x031a, B:235:0x0320, B:236:0x0323, B:237:0x032f, B:240:0x0338, B:242:0x033c, B:243:0x033f, B:245:0x0343, B:246:0x0346, B:247:0x0352, B:257:0x037e, B:258:0x039a, B:261:0x039f, B:263:0x03a7, B:265:0x03b4, B:267:0x03c1, B:269:0x03c7, B:273:0x03de, B:275:0x03e8, B:278:0x03f8, B:281:0x03ff, B:282:0x0406, B:283:0x0407, B:285:0x040f, B:290:0x041b, B:291:0x0422, B:295:0x042e, B:297:0x0434, B:299:0x0440, B:94:0x0134, B:96:0x0138, B:98:0x014a, B:103:0x0154, B:108:0x015e, B:113:0x0168, B:115:0x016c, B:117:0x0176, B:119:0x017e, B:120:0x0185, B:122:0x0189, B:127:0x01a4, B:130:0x01ae, B:132:0x01b2, B:135:0x01ba, B:138:0x01c4, B:140:0x01c8, B:143:0x01d0, B:146:0x01da, B:148:0x01de, B:151:0x01e6, B:154:0x01f0, B:156:0x01f4, B:159:0x01fc, B:162:0x0206, B:164:0x020a, B:165:0x020e, B:168:0x0222, B:171:0x0230, B:173:0x0234, B:175:0x023f, B:178:0x024f, B:180:0x0253, B:182:0x025f, B:185:0x026d, B:187:0x0271, B:188:0x0274, B:193:0x0286, B:195:0x028a, B:197:0x0292, B:202:0x02a9, B:204:0x02ad), top: B:490:0x00cf }] */
    /* JADX WARN: Removed duplicated region for block: B:302:0x044a  */
    /* JADX WARN: Removed duplicated region for block: B:388:0x055b A[Catch: all -> 0x06c6, TryCatch #2 {all -> 0x06c6, blocks: (B:303:0x044c, B:396:0x0588, B:399:0x0593, B:401:0x0599, B:460:0x0686, B:462:0x068c, B:465:0x069f, B:466:0x06bd, B:306:0x045a, B:311:0x0463, B:316:0x046c, B:321:0x0475, B:331:0x0499, B:385:0x0551, B:327:0x0481, B:328:0x0488, B:329:0x0490, B:330:0x0495, B:335:0x04a8, B:340:0x04b2, B:345:0x04bb, B:350:0x04c4, B:355:0x04cd, B:356:0x04d4, B:358:0x04d8, B:360:0x04dc, B:361:0x04e1, B:362:0x04eb, B:364:0x04ef, B:366:0x04f3, B:367:0x04f7, B:368:0x0500, B:370:0x0504, B:372:0x0508, B:373:0x050e, B:374:0x0518, B:376:0x051c, B:378:0x0520, B:379:0x0526, B:384:0x054c, B:382:0x0531, B:383:0x054b, B:388:0x055b, B:390:0x0572, B:392:0x0578, B:394:0x0582, B:467:0x06be, B:468:0x06c5), top: B:482:0x044c, inners: #1 }] */
    /* JADX WARN: Removed duplicated region for block: B:398:0x058e  */
    /* JADX WARN: Removed duplicated region for block: B:399:0x0593 A[Catch: all -> 0x06c6, TryCatch #2 {all -> 0x06c6, blocks: (B:303:0x044c, B:396:0x0588, B:399:0x0593, B:401:0x0599, B:460:0x0686, B:462:0x068c, B:465:0x069f, B:466:0x06bd, B:306:0x045a, B:311:0x0463, B:316:0x046c, B:321:0x0475, B:331:0x0499, B:385:0x0551, B:327:0x0481, B:328:0x0488, B:329:0x0490, B:330:0x0495, B:335:0x04a8, B:340:0x04b2, B:345:0x04bb, B:350:0x04c4, B:355:0x04cd, B:356:0x04d4, B:358:0x04d8, B:360:0x04dc, B:361:0x04e1, B:362:0x04eb, B:364:0x04ef, B:366:0x04f3, B:367:0x04f7, B:368:0x0500, B:370:0x0504, B:372:0x0508, B:373:0x050e, B:374:0x0518, B:376:0x051c, B:378:0x0520, B:379:0x0526, B:384:0x054c, B:382:0x0531, B:383:0x054b, B:388:0x055b, B:390:0x0572, B:392:0x0578, B:394:0x0582, B:467:0x06be, B:468:0x06c5), top: B:482:0x044c, inners: #1 }] */
    /* JADX WARN: Removed duplicated region for block: B:474:0x06cf  */
    /* JADX WARN: Removed duplicated region for block: B:496:0x0423 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private <T> T deserialze(com.alibaba.fastjson.parser.DefaultJSONParser r37, java.lang.reflect.Type r38, java.lang.Object r39, java.lang.Object r40) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 1754
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.alibaba.fastjson.parser.JavaBeanDeserializer.deserialze(com.alibaba.fastjson.parser.DefaultJSONParser, java.lang.reflect.Type, java.lang.Object, java.lang.Object):java.lang.Object");
    }

    protected FieldDeserializer getFieldDeserializerByHash(long j) {
        int i = 0;
        while (true) {
            FieldDeserializer[] fieldDeserializerArr = this.sortedFieldDeserializers;
            if (i >= fieldDeserializerArr.length) {
                return null;
            }
            FieldDeserializer fieldDeserializer = fieldDeserializerArr[i];
            if (fieldDeserializer.fieldInfo.nameHashCode == j) {
                return fieldDeserializer;
            }
            i++;
        }
    }

    protected FieldDeserializer getFieldDeserializer(String str) {
        if (str == null) {
            return null;
        }
        int i = 0;
        if (!this.beanInfo.ordered) {
            int length = this.sortedFieldDeserializers.length - 1;
            while (i <= length) {
                int i2 = (i + length) >>> 1;
                int iCompareTo = this.sortedFieldDeserializers[i2].fieldInfo.name.compareTo(str);
                if (iCompareTo < 0) {
                    i = i2 + 1;
                } else {
                    if (iCompareTo <= 0) {
                        return this.sortedFieldDeserializers[i2];
                    }
                    length = i2 - 1;
                }
            }
            return null;
        }
        while (true) {
            FieldDeserializer[] fieldDeserializerArr = this.sortedFieldDeserializers;
            if (i >= fieldDeserializerArr.length) {
                return null;
            }
            FieldDeserializer fieldDeserializer = fieldDeserializerArr[i];
            if (fieldDeserializer.fieldInfo.name.equalsIgnoreCase(str)) {
                return fieldDeserializer;
            }
            i++;
        }
    }

    private boolean parseField(DefaultJSONParser defaultJSONParser, String str, Object obj, Type type, Map<String, Object> map) {
        JSONLexer jSONLexer = defaultJSONParser.lexer;
        FieldDeserializer fieldDeserializer = getFieldDeserializer(str);
        if (fieldDeserializer == null) {
            boolean zStartsWith = str.startsWith("is");
            for (FieldDeserializer fieldDeserializer2 : this.sortedFieldDeserializers) {
                FieldInfo fieldInfo = fieldDeserializer2.fieldInfo;
                Class<?> cls = fieldInfo.fieldClass;
                String str2 = fieldInfo.name;
                if (str2.equalsIgnoreCase(str) || (zStartsWith && ((cls == Boolean.TYPE || cls == Boolean.class) && str2.equalsIgnoreCase(str.substring(2))))) {
                    fieldDeserializer = fieldDeserializer2;
                    break;
                }
            }
        }
        int i = Feature.SupportNonPublicField.mask;
        if (fieldDeserializer == null && ((defaultJSONParser.lexer.features & i) != 0 || (i & this.beanInfo.parserFeatures) != 0)) {
            if (this.extraFieldDeserializers == null) {
                ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap(1, 0.75f, 1);
                for (Field field : this.clazz.getDeclaredFields()) {
                    String name = field.getName();
                    if (getFieldDeserializer(name) == null) {
                        int modifiers = field.getModifiers();
                        if ((modifiers & 16) == 0 && (modifiers & 8) == 0) {
                            concurrentHashMap.put(name, field);
                        }
                    }
                }
                this.extraFieldDeserializers = concurrentHashMap;
            }
            Object obj2 = this.extraFieldDeserializers.get(str);
            if (obj2 != null) {
                if (obj2 instanceof FieldDeserializer) {
                    fieldDeserializer = (FieldDeserializer) obj2;
                } else {
                    Field field2 = (Field) obj2;
                    field2.setAccessible(true);
                    fieldDeserializer = new DefaultFieldDeserializer(defaultJSONParser.config, this.clazz, new FieldInfo(str, field2.getDeclaringClass(), field2.getType(), field2.getGenericType(), field2, 0, 0));
                    this.extraFieldDeserializers.put(str, fieldDeserializer);
                }
            }
        }
        if (fieldDeserializer == null) {
            parseExtra(defaultJSONParser, obj, str);
            return false;
        }
        jSONLexer.nextTokenWithChar(':');
        fieldDeserializer.parseField(defaultJSONParser, obj, type, map);
        return true;
    }

    void parseExtra(DefaultJSONParser defaultJSONParser, Object obj, String str) {
        Object object;
        JSONLexer jSONLexer = defaultJSONParser.lexer;
        if ((defaultJSONParser.lexer.features & Feature.IgnoreNotMatch.mask) == 0) {
            throw new JSONException("setter not found, class " + this.clazz.getName() + ", property " + str);
        }
        jSONLexer.nextTokenWithChar(':');
        Type extraType = null;
        List<ExtraTypeProvider> list = defaultJSONParser.extraTypeProviders;
        if (list != null) {
            Iterator<ExtraTypeProvider> it = list.iterator();
            while (it.hasNext()) {
                extraType = it.next().getExtraType(obj, str);
            }
        }
        if (extraType == null) {
            object = defaultJSONParser.parse();
        } else {
            object = defaultJSONParser.parseObject(extraType);
        }
        if (obj instanceof ExtraProcessable) {
            ((ExtraProcessable) obj).processExtra(str, object);
            return;
        }
        List<ExtraProcessor> list2 = defaultJSONParser.extraProcessors;
        if (list2 != null) {
            Iterator<ExtraProcessor> it2 = list2.iterator();
            while (it2.hasNext()) {
                it2.next().processExtra(obj, str, object);
            }
        }
    }

    public Object createInstance(Map<String, Object> map, ParserConfig parserConfig) throws IllegalAccessException, InstantiationException, IllegalArgumentException, InvocationTargetException {
        if (this.beanInfo.creatorConstructor == null) {
            Object objCreateInstance = createInstance((DefaultJSONParser) null, this.clazz);
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                FieldDeserializer fieldDeserializer = getFieldDeserializer(entry.getKey());
                if (fieldDeserializer != null) {
                    Object value = entry.getValue();
                    Method method = fieldDeserializer.fieldInfo.method;
                    if (method != null) {
                        method.invoke(objCreateInstance, TypeUtils.cast(value, method.getGenericParameterTypes()[0], parserConfig));
                    } else {
                        fieldDeserializer.fieldInfo.field.set(objCreateInstance, TypeUtils.cast(value, fieldDeserializer.fieldInfo.fieldType, parserConfig));
                    }
                }
            }
            return objCreateInstance;
        }
        FieldInfo[] fieldInfoArr = this.beanInfo.fields;
        int length = fieldInfoArr.length;
        Object[] objArr = new Object[length];
        for (int i = 0; i < length; i++) {
            objArr[i] = map.get(fieldInfoArr[i].name);
        }
        if (this.beanInfo.creatorConstructor == null) {
            return null;
        }
        try {
            return this.beanInfo.creatorConstructor.newInstance(objArr);
        } catch (Exception e) {
            throw new JSONException("create instance error, " + this.beanInfo.creatorConstructor.toGenericString(), e);
        }
    }

    protected JavaBeanDeserializer getSeeAlso(ParserConfig parserConfig, JavaBeanInfo javaBeanInfo, String str) {
        if (javaBeanInfo.jsonType == null) {
            return null;
        }
        for (Class<?> cls : javaBeanInfo.jsonType.seeAlso()) {
            ObjectDeserializer deserializer = parserConfig.getDeserializer(cls);
            if (deserializer instanceof JavaBeanDeserializer) {
                JavaBeanDeserializer javaBeanDeserializer = (JavaBeanDeserializer) deserializer;
                JavaBeanInfo javaBeanInfo2 = javaBeanDeserializer.beanInfo;
                if (javaBeanInfo2.typeName.equals(str)) {
                    return javaBeanDeserializer;
                }
                JavaBeanDeserializer seeAlso = getSeeAlso(parserConfig, javaBeanInfo2, str);
                if (seeAlso != null) {
                    return seeAlso;
                }
            }
        }
        return null;
    }
}
