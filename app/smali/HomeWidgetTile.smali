.class public final Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;
.super Ljava/lang/Object;
.implements Ln4/a;
.implements Ln4/c;

.field private final context:Landroid/content/Context;
.field private edit:Ln4/a;
.field private final widget:LQ3/Z8;

.method public constructor <init>(Landroid/content/Context;LQ3/Z8;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p2, p0, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->widget:LQ3/Z8;
    iput-object p1, p0, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->context:Landroid/content/Context;
    return-void
.end method

.method public static draw(LZ/o;Ln4/a;LN/p;LQ3/Z8;)V
    .locals 3
    # Key the Android view by widget so replacing a tile also replaces its content.
    const v0, 0x31320001
    invoke-virtual {p2, v0, p3}, LN/p;->T(ILjava/lang/Object;)V
    sget-object v0, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;
    invoke-virtual {p2, v0}, LN/p;->k(LN/m0;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/content/Context;
    new-instance v1, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;
    invoke-direct {v1, v0, p3}, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;-><init>(Landroid/content/Context;LQ3/Z8;)V
    iput-object p1, v1, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->edit:Ln4/a;
    invoke-static {p0, v1, p1}, LQ3/ya;->F(LZ/o;Ln4/a;Ln4/a;)LZ/o;
    move-result-object v0
    const/4 v2, 0x0
    invoke-static {v2, p2, v0, v1}, Landroidx/compose/ui/viewinterop/a;->a(ILN/p;LZ/o;Ln4/c;)V
    invoke-virtual {p2}, LN/p;->s()V
    return-void
.end method

.method public a()Ljava/lang/Object;
    .locals 3
    iget-object v1, p0, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->widget:LQ3/Z8;
    invoke-static {v1}, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->needsLocation(LQ3/Z8;)Z
    move-result v0
    if-eqz v0, :open
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->edit:Ln4/a;
    invoke-static {v0, v1}, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->configure(Ln4/a;LQ3/Z8;)V
    sget-object v0, Lb4/n;->a:Lb4/n;
    return-object v0

    :open
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->context:Landroid/content/Context;
    iget-object v1, p0, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->widget:LQ3/Z8;
    iget-object v2, v1, LQ3/Z8;->a:Ljava/lang/String;
    iget-object v1, v1, LQ3/Z8;->b:LQ3/b9;
    invoke-virtual {v1}, Ljava/lang/Enum;->name()Ljava/lang/String;
    move-result-object v1
    invoke-static {v0, v1, v2}, Lcom/jeremykenedy/firetv/ui/HomeWidget;->open(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
    sget-object v0, Lb4/n;->a:Lb4/n;
    return-object v0
.end method

.method public b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3
    check-cast p1, Landroid/content/Context;
    iget-object v1, p0, Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;->widget:LQ3/Z8;
    iget-object v2, v1, LQ3/Z8;->a:Ljava/lang/String;
    iget-object v1, v1, LQ3/Z8;->b:LQ3/b9;
    invoke-virtual {v1}, Ljava/lang/Enum;->name()Ljava/lang/String;
    move-result-object v1
    invoke-static {p1, v1, v2}, Lcom/jeremykenedy/firetv/ui/HomeWidget;->create(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/view/View;
    move-result-object v0
    return-object v0
.end method

.method public static needsLocation(LQ3/Z8;)Z
    .locals 2
    iget-object v0, p0, LQ3/Z8;->b:LQ3/b9;
    sget-object v1, LQ3/b9;->k:LQ3/b9;
    if-eq v0, v1, :weather
    sget-object v1, LQ3/b9;->r:LQ3/b9;
    if-eq v0, v1, :weather
    sget-object v1, LQ3/b9;->s:LQ3/b9;
    if-ne v0, v1, :ready
    :weather
    iget-object v0, p0, LQ3/Z8;->d:Ljava/util/Map;
    const-string v1, "location"
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :missing
    check-cast v0, Ljava/lang/String;
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    return v0
    :ready
    const/4 v0, 0x0
    return v0
    :missing
    const/4 v0, 0x1
    return v0
.end method

# Reuse the launcher's Add action at the current column and row.
.method private static configure(Ln4/a;LQ3/Z8;)V
    .locals 6
    instance-of v0, p0, LQ3/c9;
    if-eqz v0, :picker
    move-object v0, p0
    check-cast v0, LQ3/c9;
    iget-object v1, v0, LQ3/c9;->h:Ln4/e;
    instance-of v2, v1, LQ3/Z3;
    if-eqz v2, :picker
    check-cast v1, LQ3/Z3;
    iget-object v1, v1, LQ3/Z3;->h:LQ3/T3;
    iget v2, v0, LQ3/c9;->i:I
    invoke-virtual {v1}, LQ3/T3;->G()Ljava/util/List;
    move-result-object v3
    invoke-static {v2, v3}, Lc4/r;->D0(ILjava/util/List;)Ljava/lang/Object;
    move-result-object v3
    if-eqz v3, :picker
    check-cast v3, LQ3/Y8;
    iget-object v3, v3, LQ3/Y8;->a:Ljava/util/List;
    invoke-interface {v3, p1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I
    move-result v3
    if-ltz v3, :picker
    iget-object v4, v1, LQ3/T3;->a:Landroid/content/SharedPreferences;
    new-instance v5, LQ3/E4;
    invoke-direct {v5, v1, v3, v2, v4}, LQ3/E4;-><init>(LQ3/T3;ZILandroid/content/SharedPreferences;)V
    iget-object v1, p1, LQ3/Z8;->b:LQ3/b9;
    iget-object v2, p1, LQ3/Z8;->c:LQ3/a9;
    invoke-virtual {v5, v1, v2}, LQ3/E4;->h(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
    :picker
    invoke-interface {p0}, Ln4/a;->a()Ljava/lang/Object;
    return-void
.end method
