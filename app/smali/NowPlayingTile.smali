.class public final Lcom/jeremykenedy/firetv/ui/NowPlayingTile;
.super Ljava/lang/Object;
.implements Ln4/a;
.implements Ln4/c;

.field private final context:Landroid/content/Context;

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lcom/jeremykenedy/firetv/ui/NowPlayingTile;->context:Landroid/content/Context;
    return-void
.end method

.method public static draw(LZ/o;Ln4/a;LN/p;)V
    .locals 3
    sget-object v0, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;
    invoke-virtual {p2, v0}, LN/p;->k(LN/m0;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/content/Context;
    new-instance v1, Lcom/jeremykenedy/firetv/ui/NowPlayingTile;
    invoke-direct {v1, v0}, Lcom/jeremykenedy/firetv/ui/NowPlayingTile;-><init>(Landroid/content/Context;)V
    invoke-static {p0, v1, p1}, LQ3/ya;->F(LZ/o;Ln4/a;Ln4/a;)LZ/o;
    move-result-object v0
    const/4 v2, 0x0
    invoke-static {v2, p2, v0, v1}, Landroidx/compose/ui/viewinterop/a;->a(ILN/p;LZ/o;Ln4/c;)V
    return-void
.end method

.method public a()Ljava/lang/Object;
    .locals 3
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/NowPlayingTile;->context:Landroid/content/Context;
    const-class v1, Lcom/jeremykenedy/firetv/ui/NowPlayingActivity;
    new-instance v2, Landroid/content/Intent;
    invoke-direct {v2, v0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
    invoke-virtual {v0, v2}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    sget-object v0, Lb4/n;->a:Lb4/n;
    return-object v0
.end method

.method public b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1
    check-cast p1, Landroid/content/Context;
    new-instance v0, Lcom/jeremykenedy/firetv/ui/NowPlayingView;
    invoke-direct {v0, p1}, Lcom/jeremykenedy/firetv/ui/NowPlayingView;-><init>(Landroid/content/Context;)V
    return-object v0
.end method
