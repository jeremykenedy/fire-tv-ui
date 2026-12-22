.class public final Lcom/jeremykenedy/firetv/ui/HomeWidgetTile;
.super Ljava/lang/Object;
.implements Ln4/a;
.implements Ln4/c;

.field private final context:Landroid/content/Context;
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
    invoke-static {p0, v1, p1}, LQ3/ya;->F(LZ/o;Ln4/a;Ln4/a;)LZ/o;
    move-result-object v0
    const/4 v2, 0x0
    invoke-static {v2, p2, v0, v1}, Landroidx/compose/ui/viewinterop/a;->a(ILN/p;LZ/o;Ln4/c;)V
    invoke-virtual {p2}, LN/p;->s()V
    return-void
.end method

.method public a()Ljava/lang/Object;
    .locals 3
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
