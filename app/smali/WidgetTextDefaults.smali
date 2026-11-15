.class public final Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;
.super Ljava/lang/Object;

# The picker shares the live palette, including colors sampled from images.
.field private static preferences:Landroid/content/SharedPreferences;
.field private static background:LN/t;

.method public static color(LQ3/T3;)J
    .locals 2
    iget-object v0, p0, LQ3/T3;->a:Landroid/content/SharedPreferences;
    invoke-virtual {p0}, LQ3/T3;->E()LN/t;
    move-result-object v1
    sput-object v0, Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;->preferences:Landroid/content/SharedPreferences;
    sput-object v1, Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;->background:LN/t;
    invoke-static {v0, v1}, Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;->color(Landroid/content/SharedPreferences;LN/t;)J
    move-result-wide v0
    return-wide v0
.end method

.method public static color(Landroid/content/SharedPreferences;)J
    .locals 2
    sget-object v0, Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;->preferences:Landroid/content/SharedPreferences;
    if-ne p0, v0, :from_preferences
    sget-object v1, Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;->background:LN/t;
    if-nez v1, :ready
    :from_preferences
    new-instance v1, LN/t;
    invoke-direct {v1, p0}, LN/t;-><init>(Landroid/content/SharedPreferences;)V
    :ready
    invoke-static {p0, v1}, Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;->color(Landroid/content/SharedPreferences;LN/t;)J
    move-result-wide v0
    return-wide v0
.end method

.method private static color(Landroid/content/SharedPreferences;LN/t;)J
    .locals 8
    move-object v7, p0
    move-object v0, p1
    iget-object v0, v0, LN/t;->g:Ljava/lang/Object;
    check-cast v0, LN/g0;
    invoke-virtual {v0}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/util/List;
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z
    move-result v1
    if-nez v1, :empty_palette
    const/4 v1, 0x0
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lg0/v;
    iget-wide v0, v0, Lg0/v;->a:J
    goto :palette_ready
    :empty_palette
    sget-wide v0, Lg0/v;->f:J
    :palette_ready
    invoke-static {v0, v1}, Lg0/v;->i(J)F
    move-result v2
    invoke-static {v0, v1}, Lg0/v;->h(J)F
    move-result v3
    invoke-static {v0, v1}, Lg0/v;->f(J)F
    move-result v4
    const-string v5, "color_widget_bg_color_argb"
    const/4 v6, -0x1
    invoke-interface {v7, v5, v6}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
    move-result v5
    const/high16 v0, -0x80000000
    if-ne v5, v0, :background_ready
    const/4 v5, -0x1
    :background_ready
    const-string v6, "color_widget_bg_color_opacity"
    const/16 v0, 0x35
    invoke-interface {v7, v6, v0}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
    move-result v6
    invoke-static {v2, v3, v4, v5, v6}, Lcom/jeremykenedy/firetv/ui/WidgetTextContrast;->color(FFFII)I
    move-result v0
    invoke-static {v0}, Lg0/M;->c(I)J
    move-result-wide v0
    return-wide v0
.end method

.method public static initialize(LQ3/T3;)V
    .locals 5
    iget-object v0, p0, LQ3/T3;->a:Landroid/content/SharedPreferences;
    const-string v1, "widget_text_color"
    invoke-static {p0}, Lcom/jeremykenedy/firetv/ui/WidgetTextDefaults;->color(LQ3/T3;)J
    move-result-wide v2
    const/16 v4, 0x64
    invoke-static {v0, v1, v2, v3, v4}, LQ3/P;->h(Landroid/content/SharedPreferences;Ljava/lang/String;JI)Lb4/g;
    move-result-object v0
    iget-object v1, v0, Lb4/g;->g:Ljava/lang/Object;
    iget-object v2, p0, LQ3/T3;->h1:LN/g0;
    invoke-virtual {v2, v1}, LN/g0;->setValue(Ljava/lang/Object;)V
    iget-object v1, v0, Lb4/g;->h:Ljava/lang/Object;
    iget-object v2, p0, LQ3/T3;->i1:LN/g0;
    invoke-virtual {v2, v1}, LN/g0;->setValue(Ljava/lang/Object;)V
    return-void
.end method
